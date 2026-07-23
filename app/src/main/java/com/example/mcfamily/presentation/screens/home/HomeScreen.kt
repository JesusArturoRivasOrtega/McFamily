package com.example.mcfamily.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mcfamily.presentation.components.*
import com.example.mcfamily.presentation.theme.*

@Composable
fun HomeScreen(
    onNavigateToWellness: () -> Unit,
    onNavigateToAgenda: () -> Unit,
    onNavigateToMemory: () -> Unit,
    onNavigateToChatbot: () -> Unit,
    onNavigateToResources: () -> Unit,
    onNavigateToMinigames: () -> Unit,          // ← PARÁMETRO NECESARIO
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
    ) {
        HomeHeader(
            greeting      = state.greeting,
            caregiverName = state.familyProfile?.caregiverName ?: "Cargando...",
            childName     = state.familyProfile?.childName ?: ""
        )

        Column(
            modifier              = Modifier.padding(horizontal = 16.dp),
            verticalArrangement   = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            WellnessStateCard(
                sleepScore   = state.wellnessState.sleepScore,
                energyScore  = state.wellnessState.energyScore,
                stressScore  = state.wellnessState.stressScore,
                emotionEmoji = state.wellnessState.emotionLevel?.emoji ?: "\uD83D\uDE10",
                onCheckIn    = onNavigateToWellness
            )

            // Fila 1 — Agenda + Apoyo
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    icon     = Icons.Filled.CalendarMonth,
                    iconTint = OrangePrimary,
                    title    = "Agenda",
                    subtitle = "Próximas citas",
                    onClick  = onNavigateToAgenda,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon     = Icons.Filled.ChatBubbleOutline,
                    iconTint = InfoBlue,
                    title    = "Apoyo",
                    subtitle = "Chat de ayuda",
                    onClick  = onNavigateToChatbot,
                    modifier = Modifier.weight(1f)
                )
            }

            // Fila 2 — Memoria + Recursos
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    icon     = Icons.Filled.Favorite,
                    iconTint = MemoryGradientStart,
                    title    = "Memoria",
                    subtitle = "Tu historia",
                    onClick  = onNavigateToMemory,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon     = Icons.Filled.MenuBook,
                    iconTint = SuccessGreen,
                    title    = "Recursos",
                    subtitle = "Información útil",
                    onClick  = onNavigateToResources,
                    modifier = Modifier.weight(1f)
                )
            }

            // Fila 3 — Minijuegos
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    icon     = Icons.Filled.SportsEsports,
                    iconTint = Color(0xFF6A1B9A),
                    title    = "Minijuegos",
                    subtitle = "Juega con tu hijo",
                    onClick  = onNavigateToMinigames,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            InfoBanner(
                icon            = Icons.Filled.Favorite,
                iconTint        = BannerBlueForeground,
                title           = "Estamos contigo",
                message         = "Recuerda que no estás sola. Si necesitas hablar o apoyo, estamos aquí para ti.",
                backgroundColor = BannerBlueBackground
            )

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun HomeHeader(greeting: String, caregiverName: String, childName: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(listOf(HomeGradientStart, HomeGradientEnd)),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .padding(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 28.dp)
    ) {
        Column {
            Text(
                text  = "$greeting,",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.9f)
            )
            Text(
                text       = caregiverName,
                style      = MaterialTheme.typography.headlineMedium,
                color      = Color.White,
                fontWeight = FontWeight.Bold
            )
            if (childName.isNotEmpty()) {
                Text(
                    text  = "Cuidando de $childName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun WellnessStateCard(
    sleepScore: Int,
    energyScore: Int,
    stressScore: Int,
    emotionEmoji: String,
    onCheckIn: () -> Unit
) {
    McCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column {
                Text("Estado de hoy",    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Último registro", style = MaterialTheme.typography.bodySmall,   color = TextSecondary)
            }
            Box(
                modifier         = Modifier.size(48.dp).background(OrangeSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(emotionEmoji, fontSize = 24.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            MetricDisplay(icon = "\uD83C\uDF19", label = "Sueño",   value = "$sleepScore/10")
            MetricDisplay(icon = "⚡",            label = "Energía", value = "$energyScore/10")
            MetricDisplay(icon = "\uD83C\uDF0A", label = "Estrés",  value = "$stressScore/10")
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick  = onCheckIn,
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(12.dp)
        ) {
            Text("Hacer check-in del día")
        }
    }
}
