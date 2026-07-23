package com.example.mcfamily.presentation.child.screens.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mcfamily.domain.model.GameType
import com.example.mcfamily.presentation.child.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildGamesScreen(
    onBack: () -> Unit,
    onNavigateToGame: (roomId: String, gameType: GameType, isHost: Boolean) -> Unit,
    viewModel: ChildGamesViewModel = hiltViewModel()   // ← ViewModel propio, no MinigamesViewModel
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.createdRoom) {
        val room = state.createdRoom
        if (room != null) {
            viewModel.clearRoom()
            onNavigateToGame(room.id, room.gameType, true)
        }
    }
    LaunchedEffect(state.joinedRoom) {
        val room = state.joinedRoom
        if (room != null) {
            viewModel.clearRoom()
            onNavigateToGame(room.id, room.gameType, false)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChildBg)
    ) {
        TopAppBar(
            title = { Text("🎮 Juegos", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor             = ChildBlue,
                titleContentColor          = Color.White,
                navigationIconContentColor = Color.White
            )
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Banner ──
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(20.dp),
                colors   = CardDefaults.cardColors(containerColor = ChildBlueDark)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🎉", fontSize = 36.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("¡Juega con tu familia!", color = Color.White, fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium)
                        Text("Elige un juego y crea o únete a una sala",
                            color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Text("Elige tu juego", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = ChildTextPrimary)

            // ── Tarjetas individuales con tipo explícito ──
            ChildGameSelectCard(
                title       = "🐱 Gato",
                description = "¡Haz 3 en raya antes que el rival! X vs O",
                borderColor = GameCardBorder1,
                isSelected  = state.selectedGame == GameType.TIC_TAC_TOE,
                onClick     = { viewModel.selectGame(GameType.TIC_TAC_TOE) }
            )
            ChildGameSelectCard(
                title       = "🧠 Memorama",
                description = "Encuentra todas las parejas de cartas",
                borderColor = GameCardBorder2,
                isSelected  = state.selectedGame == GameType.MEMORAMA,
                onClick     = { viewModel.selectGame(GameType.MEMORAMA) }
            )
            ChildGameSelectCard(
                title       = "🔲 Timbiriche",
                description = "Traza líneas y cierra el mayor número de cuadros",
                borderColor = GameCardBorder3,
                isSelected  = state.selectedGame == GameType.TIMBIRICHE,
                onClick     = { viewModel.selectGame(GameType.TIMBIRICHE) }
            )

            // ── Botones crear / unirse ──
            if (state.selectedGame != null) {
                Text("¿Cómo quieres jugar?", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, color = ChildTextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick  = { viewModel.createRoom() },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape    = RoundedCornerShape(16.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = ChildGreen),
                        enabled  = !state.isLoading
                    ) { Text("➕ Crear sala", fontWeight = FontWeight.Bold) }

                    Button(
                        onClick  = { viewModel.showJoinDialog() },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape    = RoundedCornerShape(16.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = ChildBlue),
                        enabled  = !state.isLoading
                    ) { Text("🔗 Unirse", fontWeight = FontWeight.Bold) }
                }
            }

            // ── Sala esperando segundo jugador ──
            val waitingRoom = state.waitingRoom
            if (waitingRoom != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(20.dp),
                    colors   = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier            = Modifier.padding(20.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎉 ¡Sala lista!", style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold, color = ChildTextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Comparte este código con tu familiar:",
                            style = MaterialTheme.typography.bodyMedium, color = ChildTextSecondary)
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ChildBlue)) {
                            Text(
                                text          = waitingRoom.code,
                                fontSize      = 44.sp,
                                fontWeight    = FontWeight.ExtraBold,
                                color         = Color.White,
                                modifier      = Modifier.padding(horizontal = 28.dp, vertical = 10.dp),
                                letterSpacing = 10.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        CircularProgressIndicator(color = ChildBlue, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Esperando...", style = MaterialTheme.typography.bodySmall, color = ChildTextSecondary)
                    }
                }

                LaunchedEffect(waitingRoom.id) {
                    viewModel.observeWaitingRoom(waitingRoom.id) { room ->
                        viewModel.clearRoom()
                        onNavigateToGame(room.id, room.gameType, true)
                    }
                }
            }

            val errorMsg = state.error
            if (errorMsg != null) {
                Text(errorMsg, color = Color.Red, style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // ── Dialog unirse ──
    if (state.showJoinDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideJoinDialog() },
            title = { Text("🔑 Unirse a sala", fontWeight = FontWeight.Bold) },
            text  = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Escribe el código de 4 letras:", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value         = state.joinCode,
                        onValueChange = { v -> if (v.length <= 4) viewModel.updateJoinCode(v.uppercase()) },
                        label       = { Text("Código") },
                        placeholder = { Text("ABCD") },
                        modifier    = Modifier.fillMaxWidth(),
                        shape       = RoundedCornerShape(12.dp),
                        singleLine  = true
                    )
                    val err = state.error
                    if (err != null) Text(err, color = Color.Red, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick  = { viewModel.joinRoom() },
                    enabled  = state.joinCode.length == 4 && !state.isLoading,
                    shape    = RoundedCornerShape(12.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = ChildBlue)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("¡Entrar!")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideJoinDialog() }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun ChildGameSelectCard(
    title: String,
    description: String,
    borderColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .border(if (isSelected) 3.dp else 1.dp,
                if (isSelected) ChildBlue else borderColor,
                RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = if (isSelected) ChildBlueSoft else Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title.substringBefore(" "), fontSize = 40.sp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title.substringAfter(" "), style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold, color = ChildTextPrimary)
                Text(description, style = MaterialTheme.typography.bodySmall, color = ChildTextSecondary)
            }
            if (isSelected) Text("✓", fontSize = 20.sp, color = ChildBlue, fontWeight = FontWeight.ExtraBold)
        }
    }
}
