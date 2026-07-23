package com.example.mcfamily.presentation.child.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mcfamily.presentation.child.theme.*

@Composable
fun ChildHomeScreen(
    onNavigateToGames: () -> Unit,
    onNavigateToDrawing: () -> Unit,
    onSignOut: () -> Unit,
    viewModel: ChildHomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChildBg)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Header "Viaje de Esperanza" ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5))),
                    RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .padding(start = 20.dp, end = 12.dp, top = 52.dp, bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "✨ Viaje de Esperanza",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "¡Hola, ${state.childName.ifEmpty { "campeón" }}! ¿Qué quieres descubrir hoy?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
                IconButton(onClick = onSignOut) {
                    Icon(Icons.Default.Logout, contentDescription = "Salir", tint = Color.White.copy(alpha = 0.8f))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {

            // ── Tabs de categoría ──
            var selectedTab by remember { mutableStateOf(0) }
            val tabs = listOf("🎮 Juega", "🎨 Crea", "📖 Lee", "💛 Siente")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { index, tab ->
                    ChildCategoryTab(
                        label = tab,
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            when (selectedTab) {
                0 -> JuegaSection(onNavigateToGames = onNavigateToGames)
                1 -> CreaSection(onNavigateToDrawing = onNavigateToDrawing)
                2 -> LeeSection()
                3 -> SienteSection()
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ChildCategoryTab(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) ChildBlue else Color.White)
            .border(
                width = if (selected) 0.dp else 1.dp,
                color = if (selected) Color.Transparent else Color(0xFFDDE7F0),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Color.White else ChildTextSecondary,
            textAlign = TextAlign.Center,
            fontSize = 11.sp
        )
    }
}

// ── Sección Juega ──
@Composable
private fun JuegaSection(onNavigateToGames: () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🎮", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Juega", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = ChildBlue)
        }
        Spacer(modifier = Modifier.height(12.dp))

        val games = listOf(
            Triple("🐱 Gato",       "¡Reta a un amigo! X vs O.",      GameCardBorder1),
            Triple("🧠 Memorama",   "Encuentra las parejas.",           GameCardBorder2),
            Triple("🔲 Timbiriche", "Cierra más cuadros que tu rival.", GameCardBorder3),
            Triple("🎯 Retos",      "Supera nuevas metas cada día.",    GameCardBorder4),
        )

        // Grid 2x2
        for (row in 0..1) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (col in 0..1) {
                    val idx = row * 2 + col
                    val (title, desc, border) = games[idx]
                    ChildGameCard(
                        title = title,
                        description = desc,
                        borderColor = border,
                        onClick = { if (idx < 3) onNavigateToGames() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (row == 0) Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ChildGameCard(
    title: String,
    description: String,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(2.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title.substringBefore(" "), fontSize = 36.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                title.substringAfter(" "),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ChildTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = ChildTextSecondary)
        }
    }
}

// ── Sección Crea ──
@Composable
private fun CreaSection(onNavigateToDrawing: () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🎨", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Crea", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = ChildPink)
        }
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToDrawing),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🖌️", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Mi dibujo libre", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, color = ChildTextPrimary)
                Text("Dibuja lo que quieras y guárdalo",
                    style = MaterialTheme.typography.bodySmall, color = ChildTextSecondary,
                    textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onNavigateToDrawing,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ChildPink)
                ) { Text("¡Dibujar ahora!") }
            }
        }
    }
}

// ── Sección Lee ──
@Composable
private fun LeeSection() {
    val cuentos = listOf(
        "📖" to "El valiente corazón",
        "🦁" to "León que no tenía miedo",
        "🌈" to "Arcoíris de emociones"
    )
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("📖", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Lee", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = ChildGreen)
        }
        Spacer(modifier = Modifier.height(12.dp))
        cuentos.forEach { (emoji, titulo) ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(titulo, style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold, color = ChildTextPrimary)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("→", color = ChildGreen, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ── Sección Siente ──
@Composable
private fun SienteSection() {
    val emociones = listOf("😄" to "Alegría","😢" to "Tristeza","😠" to "Enojo","😰" to "Miedo","😌" to "Calma","🤩" to "Emoción")
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("💛", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Siente", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = ChildYellow)
        }
        Text("¿Cómo te sientes hoy?", style = MaterialTheme.typography.bodyMedium,
            color = ChildTextSecondary)
        Spacer(modifier = Modifier.height(12.dp))
        for (row in 0..1) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (col in 0..2) {
                    val (emoji, label) = emociones[row * 3 + col]
                    EmocionItem(emoji = emoji, label = label, modifier = Modifier.weight(1f))
                }
            }
            if (row == 0) Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun EmocionItem(emoji: String, label: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 32.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = ChildTextSecondary, textAlign = TextAlign.Center)
    }
}
