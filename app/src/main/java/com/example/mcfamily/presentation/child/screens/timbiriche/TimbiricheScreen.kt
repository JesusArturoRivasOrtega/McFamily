package com.example.mcfamily.presentation.screens.timbiriche

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mcfamily.presentation.theme.*
import kotlin.math.abs
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimbiricheScreen(
    roomId: String,
    isHost: Boolean,
    onBack: () -> Unit,
    viewModel: TimbiricheViewModel = hiltViewModel()
) {
    LaunchedEffect(roomId) { viewModel.init(roomId, isHost) }

    val room by viewModel.room.collectAsState()
    val tmb by viewModel.tmbState.collectAsState()
    val myId = viewModel.myId
    val isMyTurn = room?.currentTurn == myId

    // Colores del jugador
    val hostColor = Color(0xFF1565C0)
    val guestColor = Color(0xFFE53935)
    val myColor = if (isHost) hostColor else guestColor

    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        TopAppBar(
            title = { Text("Timbiriche 🔲", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Marcador ──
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
                        Text(
                            "${tmb?.scoreHost ?: 0}",
                            fontSize = 36.sp, fontWeight = FontWeight.Bold, color = hostColor
                        )
                        Text(room?.hostName ?: "...", style = MaterialTheme.typography.labelLarge)
                        if (isHost) Text("(Tú)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Text(":", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${tmb?.scoreGuest ?: 0}",
                            fontSize = 36.sp, fontWeight = FontWeight.Bold, color = guestColor
                        )
                        Text(room?.guestName ?: "...", style = MaterialTheme.typography.labelLarge)
                        if (!isHost) Text("(Tú)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }

            // ── Turno ──
            if (tmb?.winnerId?.isEmpty() == true) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isMyTurn) Color(0xFF4CAF50) else Color(0xFFEEEEEE))
                ) {
                    Text(
                        if (isMyTurn) "¡Tu turno! Traza una línea" else "Turno del rival...",
                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = if (isMyTurn) Color.White else TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // ── Tablero ──
            if (tmb != null) {
                DotsAndBoxesBoard(
                    state = tmb!!,
                    isMyTurn = isMyTurn && tmb!!.winnerId.isEmpty(),
                    hostColor = hostColor,
                    guestColor = guestColor,
                    hostId = room?.hostId ?: "",
                    onLineClick = { lineIdx -> viewModel.makeMove(lineIdx) }
                )
            } else {
                CircularProgressIndicator()
            }

            // ── Resultado ──
            if (tmb?.winnerId?.isNotEmpty() == true) {
                ResultCard(
                    winnerId = tmb!!.winnerId, myId = myId,
                    onPlayAgain = { viewModel.resetGame() }
                )
            }
        }
    }
}

@Composable
private fun DotsAndBoxesBoard(
    state: com.example.mcfamily.domain.model.TimbiricheState,
    isMyTurn: Boolean,
    hostColor: Color,
    guestColor: Color,
    hostId: String,
    onLineClick: (Int) -> Unit
) {
    // 4x4 cajas, 5x5 puntos
    val ROWS = 4
    val COLS = 4

    BoxWithConstraints(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
        val cellPx = maxWidth / (COLS + 1)
        val dotRadius = 8.dp
        val lineWidth = 8.dp
        val pad = cellPx / 2

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isMyTurn) {
                    detectTapGestures { tap ->
                        if (!isMyTurn) return@detectTapGestures
                        // Detectar qué línea se tocó
                        val cellPxF = size.width.toFloat() / (COLS + 1)
                        val padF = cellPxF / 2

                        var closestLine = -1
                        var closestDist = Float.MAX_VALUE

                        // Líneas horizontales (0-19)
                        for (row in 0..ROWS) {
                            for (col in 0 until COLS) {
                                val idx = row * COLS + col
                                if (state.lines[idx]) continue
                                val x1 = padF + col * cellPxF
                                val x2 = padF + (col + 1) * cellPxF
                                val y = padF + row * cellPxF
                                val mid = Offset((x1 + x2) / 2, y)
                                val dist = dist(tap, mid)
                                // Check if near the line segment
                                if (abs(tap.y - y) < cellPxF * 0.3f &&
                                    tap.x in (x1..x2) && dist < closestDist) {
                                    closestDist = dist
                                    closestLine = idx
                                }
                            }
                        }

                        // Líneas verticales (20-39)
                        for (row in 0 until ROWS) {
                            for (col in 0..COLS) {
                                val idx = 20 + row * (COLS + 1) + col
                                if (state.lines[idx]) continue
                                val x = padF + col * cellPxF
                                val y1 = padF + row * cellPxF
                                val y2 = padF + (row + 1) * cellPxF
                                val mid = Offset(x, (y1 + y2) / 2)
                                val dist = dist(tap, mid)
                                if (abs(tap.x - x) < cellPxF * 0.3f &&
                                    tap.y in (y1..y2) && dist < closestDist) {
                                    closestDist = dist
                                    closestLine = idx
                                }
                            }
                        }

                        if (closestLine >= 0) onLineClick(closestLine)
                    }
                }
        ) {
            val cellF = size.width / (COLS + 1)
            val padF = cellF / 2
            val dotR = dotRadius.toPx()
            val lw = lineWidth.toPx()

            // ── Cajas completadas ──
            for (row in 0 until ROWS) {
                for (col in 0 until COLS) {
                    val owner = state.boxOwner[row * COLS + col]
                    if (owner.isNotEmpty()) {
                        val color = if (owner == hostId) hostColor.copy(alpha = 0.25f)
                        else guestColor.copy(alpha = 0.25f)
                        drawRect(
                            color = color,
                            topLeft = Offset(padF + col * cellF, padF + row * cellF),
                            size = androidx.compose.ui.geometry.Size(cellF, cellF)
                        )
                    }
                }
            }

            // ── Líneas horizontales ──
            for (row in 0..ROWS) {
                for (col in 0 until COLS) {
                    val idx = row * COLS + col
                    val isDrawn = state.lines[idx]
                    val owner = state.lineOwner[idx]
                    val color = when {
                        !isDrawn -> Color.LightGray
                        owner == hostId -> hostColor
                        else -> guestColor
                    }
                    val alpha = if (!isDrawn) 0.4f else 1f
                    drawLine(
                        color = color.copy(alpha = alpha),
                        start = Offset(padF + col * cellF + dotR, padF + row * cellF),
                        end = Offset(padF + (col + 1) * cellF - dotR, padF + row * cellF),
                        strokeWidth = if (isDrawn) lw else lw * 0.5f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // ── Líneas verticales ──
            for (row in 0 until ROWS) {
                for (col in 0..COLS) {
                    val idx = 20 + row * (COLS + 1) + col
                    val isDrawn = state.lines[idx]
                    val owner = state.lineOwner[idx]
                    val color = when {
                        !isDrawn -> Color.LightGray
                        owner == hostId -> hostColor
                        else -> guestColor
                    }
                    val alpha = if (!isDrawn) 0.4f else 1f
                    drawLine(
                        color = color.copy(alpha = alpha),
                        start = Offset(padF + col * cellF, padF + row * cellF + dotR),
                        end = Offset(padF + col * cellF, padF + (row + 1) * cellF - dotR),
                        strokeWidth = if (isDrawn) lw else lw * 0.5f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // ── Puntos ──
            for (row in 0..ROWS) {
                for (col in 0..COLS) {
                    drawCircle(
                        color = Color(0xFF333333),
                        radius = dotR,
                        center = Offset(padF + col * cellF, padF + row * cellF)
                    )
                }
            }
        }
    }
}

private fun dist(a: Offset, b: Offset): Float {
    val dx = a.x - b.x; val dy = a.y - b.y
    return sqrt(dx * dx + dy * dy)
}

@Composable
private fun ResultCard(winnerId: String, myId: String, onPlayAgain: () -> Unit) {
    val (emoji, title) = when {
        winnerId == "DRAW" -> "🤝" to "¡Empate!"
        winnerId == myId -> "🏆" to "¡Ganaste!"
        else -> "😢" to "Perdiste"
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
