package com.example.mcfamily.presentation.screens.memorama

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mcfamily.domain.model.MemoramaCard
import com.example.mcfamily.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoramaScreen(
    roomId: String,
    isHost: Boolean,
    onBack: () -> Unit,
    viewModel: MemoramaViewModel = hiltViewModel()
) {
    LaunchedEffect(roomId) { viewModel.init(roomId, isHost) }

    val room by viewModel.room.collectAsState()
    val mem by viewModel.memState.collectAsState()
    val myId = viewModel.myId
    val isMyTurn = room?.currentTurn == myId

    val hostColor = Color(0xFF1565C0)
    val guestColor = Color(0xFFE53935)

    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        TopAppBar(
            title = { Text("Memorama 🃏", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { viewModel.leaveRoom(); onBack() }) {
                    Icon(Icons.Default.ArrowBack, "Salir")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Marcador ──
            Card(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${mem?.scoreHost ?: 0}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = hostColor)
                        Text(room?.hostName ?: "...", style = MaterialTheme.typography.labelLarge)
                        if (isHost) Text("(Tú)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Text("pares", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${mem?.scoreGuest ?: 0}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = guestColor)
                        Text(room?.guestName ?: "...", style = MaterialTheme.typography.labelLarge)
                        if (!isHost) Text("(Tú)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }

            // ── Turno ──
            if (mem?.winnerId?.isEmpty() == true) {
                Card(
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isMyTurn) Color(0xFF4CAF50) else Color(0xFFEEEEEE))
                ) {
                    Text(
                        if (isMyTurn) "¡Tu turno! Voltea una carta" else "Turno del rival...",
                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = if (isMyTurn) Color.White else TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // ── Grilla de cartas ──
            if (mem != null && mem!!.cards.isNotEmpty()) {
                val cards = mem!!.cards
                // 4 columnas
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in 0 until 4) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (col in 0 until 4) {
                                val idx = row * 4 + col
                                if (idx < cards.size) {
                                    MemoryCard(
                                        card = cards[idx],
                                        isMyTurn = isMyTurn && mem!!.winnerId.isEmpty(),
                                        matchedColor = if (cards[idx].matchedBy == room?.hostId) hostColor else guestColor,
                                        onClick = { viewModel.flipCard(idx) },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            } else {
                CircularProgressIndicator()
            }

            // ── Resultado ──
            if (mem?.winnerId?.isNotEmpty() == true) {
                ResultCard(
                    winnerId = mem!!.winnerId, myId = myId,
                    onPlayAgain = { viewModel.resetGame() }
                )
            }
        }
    }
}

@Composable
private fun MemoryCard(
    card: MemoramaCard,
    isMyTurn: Boolean,
    matchedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (card.isFlipped || card.isMatched) 180f else 0f,
        animationSpec = tween(durationMillis = 300), label = "flip"
    )

    val isBack = rotation < 90f

    Box(
        modifier = modifier
            .aspectRatio(0.7f)
            .graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    card.isMatched -> matchedColor.copy(alpha = 0.85f)
                    !isBack -> Color(0xFFFFF9C4)
                    else -> Color(0xFF5C6BC0)
                }
            )
            .clickable(enabled = isMyTurn && !card.isFlipped && !card.isMatched) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isBack) {
            // Reverso de la carta
            Text("🎴", fontSize = 24.sp,
                modifier = Modifier.graphicsLayer { rotationY = 0f })
        } else {
            // Frente de la carta
            Text(
                if (card.isMatched) card.emoji else card.emoji,
                fontSize = 28.sp,
                modifier = Modifier.graphicsLayer { rotationY = 180f }
            )
        }
    }
}

@Composable
private fun ResultCard(winnerId: String, myId: String, onPlayAgain: () -> Unit) {
    val (emoji, title) = when {
        winnerId == "DRAW" -> "🤝" to "¡Empate!"
        winnerId == myId -> "🏆" to "¡Ganaste todos los pares!"
        else -> "😢" to "¡Buen intento!"
    }
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (winnerId == myId) Color(0xFFF1F8E9) else Color(0xFFFFF8E1))
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 48.sp)
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onPlayAgain, shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
            ) { Text("Jugar de nuevo") }
        }
    }
}
