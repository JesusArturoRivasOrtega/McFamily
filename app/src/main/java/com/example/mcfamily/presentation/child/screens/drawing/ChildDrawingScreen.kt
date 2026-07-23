package com.example.mcfamily.presentation.child.screens.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mcfamily.presentation.child.theme.*
import kotlinx.coroutines.delay

data class DrawPath(val points: List<Offset>, val color: Color, val strokeWidth: Float)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildDrawingScreen(onBack: () -> Unit) {
    val paths = remember { mutableStateListOf<DrawPath>() }
    val currentPoints = remember { mutableStateListOf<Offset>() }
    var selectedColor by remember { mutableStateOf(ChildBlue) }
    var selectedBrushIndex by remember { mutableStateOf(1) }

    val colors = listOf(
        ChildBlue, Color(0xFFF472B6), Color(0xFF4ADE80), ChildYellow,
        Color(0xFFD8B4FE), Color(0xFFF97316), Color(0xFF1E293B), Color.White
    )
    val brushSizes = listOf(4f, 8f, 14f)

    var showSavedSnack by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(ChildBg)) {
        TopAppBar(
            title = { Text("🎨 Mi dibujo", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") }
            },
            actions = {
                IconButton(onClick = { paths.clear(); currentPoints.clear() }) {
                    Icon(Icons.Default.Delete, contentDescription = "Limpiar", tint = Color(0xFFEF4444))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
        )

        // ── Lienzo ──
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedColor, selectedBrushIndex) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints.clear()
                                currentPoints.add(offset)
                            },
                            onDrag = { change, _ ->
                                currentPoints.add(change.position)
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    paths.add(DrawPath(
                                        points = currentPoints.toList(),
                                        color = selectedColor,
                                        strokeWidth = brushSizes[selectedBrushIndex]
                                    ))
                                    currentPoints.clear()
                                }
                            }
                        )
                    }
            ) {
                // Dibujar trazos guardados
                paths.forEach { path ->
                    if (path.points.size > 1) {
                        val androidPath = Path().apply {
                            moveTo(path.points[0].x, path.points[0].y)
                            path.points.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = androidPath,
                            color = path.color,
                            style = Stroke(
                                width = path.strokeWidth * density,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
                // Trazo en curso
                if (currentPoints.size > 1) {
                    val livePath = Path().apply {
                        moveTo(currentPoints[0].x, currentPoints[0].y)
                        currentPoints.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = livePath,
                        color = selectedColor,
                        style = Stroke(
                            width = brushSizes[selectedBrushIndex] * density,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }

        // ── Controles ──
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Colores
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    colors.forEach { color ->
                        val isSelected = selectedColor == color
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 36.dp else 30.dp)
                                .shadow(if (isSelected) 4.dp else 0.dp, CircleShape)
                                .clip(CircleShape)
                                .background(color)
                                .then(if (color == Color.White) Modifier.border(1.dp, Color(0xFFE2E8F0), CircleShape) else Modifier)
                                .then(if (isSelected) Modifier.border(3.dp, ChildBlueDark, CircleShape) else Modifier)
                                .clickable { selectedColor = color }
                        )
                    }
                    // Lapiz/eraser
                    Spacer(modifier = Modifier.weight(1f))
                    Text("✏️", fontSize = 22.sp, modifier = Modifier.clickable { selectedColor = Color.White })
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tamaño del pincel
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Tamaño:", style = MaterialTheme.typography.labelMedium, color = ChildTextSecondary)
                    brushSizes.forEachIndexed { index, size ->
                        val isSelected = selectedBrushIndex == index
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 36.dp else 30.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) ChildBlueSoft else Color(0xFFF1F5F9))
                                .border(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) ChildBlue else Color(0xFFE2E8F0),
                                    CircleShape
                                )
                                .clickable { selectedBrushIndex = index },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size((size * 0.8f).dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) ChildBlue else ChildTextSecondary)
                            )
                        }
                    }
                }
            }
        }

        // ── Guardar ──
        Button(
            onClick = { showSavedSnack = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ChildBlue)
        ) {
            Text("💾 Guardar dibujo", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    // Snackbar guardado
    if (showSavedSnack) {
        LaunchedEffect(Unit) {
            delay(2000)
            showSavedSnack = false
        }
        Box(
            modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ChildGreen)
            ) {
                Text(
                    "✅ ¡Dibujo guardado!",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    color = Color.White, fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
