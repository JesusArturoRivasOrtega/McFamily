package com.example.mcfamily.presentation.child.screens.diary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mcfamily.presentation.child.theme.*

@Composable
fun ChildDiaryScreen(onBack: () -> Unit) {
    val logros = listOf(
        Triple("🏆", "Primer juego", "¡Jugaste por primera vez!"),
        Triple("🎨", "Artista", "Guardaste tu primer dibujo"),
        Triple("🤝", "Jugador social", "Jugaste con un familiar"),
        Triple("⭐", "Explorador", "Visitaste todas las secciones"),
        Triple("💪", "Campeón", "Ganaste 3 partidas seguidas"),
        Triple("🌟", "Estrella",  "Completaste 5 días seguidos"),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChildBg)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF59E0B), RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .padding(start = 20.dp, end = 20.dp, top = 52.dp, bottom = 24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("🏆", fontSize = 48.sp)
                Text("Mis Logros", style = MaterialTheme.typography.headlineMedium,
                    color = Color.White, fontWeight = FontWeight.ExtraBold)
                Text("¡Mira todo lo que has conseguido!",
                    style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Spacer(modifier = Modifier.height(8.dp))

            // Progreso
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tu progreso", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { 2f / logros.size },
                        modifier = Modifier.fillMaxWidth().height(10.dp),
                        color = Color(0xFFF59E0B),
                        trackColor = Color(0xFFFEF3C7)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("2 de ${logros.size} logros desbloqueados",
                        style = MaterialTheme.typography.bodySmall, color = ChildTextSecondary)
                }
            }

            logros.forEachIndexed { index, (emoji, title, desc) ->
                val unlocked = index < 2
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (unlocked) Color.White else Color(0xFFF8FAFC))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (unlocked) emoji else "🔒",
                            fontSize = 32.sp,
                            modifier = Modifier.size(44.dp),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (unlocked) ChildTextPrimary else ChildTextSecondary)
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = ChildTextSecondary)
                        }
                        if (unlocked) Text("✅", fontSize = 20.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
