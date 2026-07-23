package com.example.mcfamily.presentation.screens.tictactoe

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mcfamily.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacToeScreen(
    roomId: String,
    isHost: Boolean,
    onBack: () -> Unit,
    viewModel: TicTacToeViewModel = hiltViewModel()
) {
    LaunchedEffect(roomId) { viewModel.init(roomId, isHost) }

    val room by viewModel.room.collectAsState()
    val ttt by viewModel.tttState.collectAsState()
    val myId = viewModel.myId

    val mySymbol = if (isHost) "X" else "O"
    val isMyTurn = room?.currentTurn == myId

    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundLight)
    ) {
        TopAppBar(
            title = { Text("Gato ❌⭕", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { viewModel.leaveRoom(); onBack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Salir")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ── Marcador ──
            ScoreHeader(
                hostName = room?.hostName ?: "...",
                guestName = room?.guestName ?: "...",
                mySymbol = mySymbol,
                isHost = isHost
            )

            // ── Estado del turno ──
            TurnBadge(isMyTurn = isMyTurn, mySymbol = mySymbol, winnerId = ttt?.winnerId ?: "")

            // ── Tablero ──
            if (ttt != null) {
                TicTacToeBoard(
                    board = ttt!!.board,
                    winLine = ttt!!.winLine,
                    enabled = isMyTurn && ttt!!.winnerId.isEmpty(),
                    mySymbol = mySymbol,
                    onCellClick = { idx -> viewModel.makeMove(idx, mySymbol) }
                )
            } else {
                CircularProgressIndicator()
            }

            // ── Resultado ──
            if (ttt?.winnerId?.isNotEmpty() == true) {
                ResultCard(
                    winnerId = ttt!!.winnerId,
                    myId = myId,
                    hostName = room?.hostName ?: "",
                    guestName = room?.guestName ?: "",
                    onPlayAgain = { viewModel.resetGame() }
                )
            }
        }
    }
}

@Composable
private fun ScoreHeader(hostName: String, guestName: String, mySymbol: String, isHost: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("❌", fontSize = 28.sp)
                Text(hostName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                if (isHost) Text("(Tú)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Text("VS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextSecondary)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⭕", fontSize = 28.sp)
                Text(guestName.ifEmpty { "Esperando..." }, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                if (!isHost) Text("(Tú)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun TurnBadge(isMyTurn: Boolean, mySymbol: String, winnerId: String) {
    if (winnerId.isNotEmpty()) return
    val bg by animateColorAsState(
        targetValue = if (isMyTurn) Color(0xFF4CAF50) else Color(0xFFE57373),
        animationSpec = tween(300), label = "turnColor"
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Text(
            text = if (isMyTurn) "¡Tu turno! Jugas con $mySymbol" else "Turno del otro jugador...",
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TicTacToeBoard(
    board: List<String>,
    winLine: List<Int>,
    enabled: Boolean,
    mySymbol: String,
    onCellClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (col in 0..2) {
                        val idx = row * 3 + col
                        val isWinCell = idx in winLine
                        TicTacToeCell(
                            value = board[idx],
                            isWinCell = isWinCell,
                            onClick = { if (board[idx].isEmpty() && enabled) onCellClick(idx) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TicTacToeCell(value: String, isWinCell: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val bg by animateColorAsState(
        targetValue = when {
            isWinCell -> Color(0xFFFFF9C4)
            value == "X" -> Color(0xFFE3F2FD)
            value == "O" -> Color(0xFFFCE4EC)
            else -> Color(0xFFF5F5F5)
        },
        animationSpec = tween(250), label = "cellBg"
    )
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(
                width = if (isWinCell) 2.dp else 0.dp,
                color = if (isWinCell) Color(0xFFFBC02D) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = value.isEmpty()) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            color = if (value == "X") InfoBlue else ErrorRed
        )
    }
}

@Composable
private fun ResultCard(
    winnerId: String,
    myId: String,
    hostName: String,
    guestName: String,
    onPlayAgain: () -> Unit
) {
    val (emoji, title, subtitle) = when {
        winnerId == "DRAW" -> Triple("🤝", "¡Empate!", "Muy bien los dos")
        winnerId == myId -> Triple("🏆", "¡Ganaste!", "¡Excelente partida!")
        else -> Triple("😢", "Perdiste", "¡Sigue intentando!")
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (winnerId == myId) Color(0xFFF1F8E9) else Color(0xFFFFF8E1)
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(emoji, fontSize = 48.sp)
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
            ) {
                Text("Jugar de nuevo")
            }
        }
    }
}
