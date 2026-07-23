package com.example.mcfamily.presentation.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mcfamily.presentation.components.*
import com.example.mcfamily.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(
    onSignOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Header gradiente azul → púrpura ──
        GradientHeader(
            startColor = ProfileGradientStart,
            endColor = ProfileGradientEnd
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Mi Perfil",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Avatar
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(Color.White.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("\uD83D\uDC69", fontSize = 36.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Familia ${profile?.familyName ?: ""}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Miembro desde ${profile?.memberSince ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(16.dp))

            // ── Información familiar ──
            SectionTitle("Información familiar")

            IconInfoRow(
                icon = Icons.Filled.Person,
                iconTint = InfoBlue,
                label = "Cuidador principal",
                value = profile?.caregiverName ?: "-"
            )
            Spacer(modifier = Modifier.height(8.dp))
            IconInfoRow(
                icon = Icons.Filled.ChildCare,
                iconTint = OrangePrimary,
                label = "Niño en tratamiento",
                value = profile?.childName ?: "-"
            )
            Spacer(modifier = Modifier.height(8.dp))

            val dateStr = profile?.admissionDate?.let {
                SimpleDateFormat("dd 'de' MMMM, yyyy", Locale("es", "MX")).format(it)
            } ?: "-"
            IconInfoRow(
                icon = Icons.Filled.CalendarMonth,
                iconTint = InfoBlue,
                label = "Fecha de ingreso",
                value = dateStr
            )
            Spacer(modifier = Modifier.height(8.dp))
            IconInfoRow(
                icon = Icons.Filled.Home,
                iconTint = MemoryGradientEnd,
                label = "Habitación",
                value = "Habitación ${profile?.roomNumber ?: "-"}"
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Información de contacto ──
            SectionTitle("Información de contacto")

            IconInfoRow(
                icon = Icons.Filled.Phone,
                iconTint = InfoBlue,
                label = "Teléfono",
                value = profile?.phone ?: "-"
            )
            Spacer(modifier = Modifier.height(8.dp))
            IconInfoRow(
                icon = Icons.Filled.Email,
                iconTint = InfoBlue,
                label = "Email",
                value = profile?.email ?: "-"
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Configuración ──
            SectionTitle("Configuración")

            SettingsItem(icon = Icons.Outlined.Notifications, label = "Notificaciones")
            SettingsItem(icon = Icons.Outlined.Lock, label = "Privacidad")
            SettingsItem(icon = Icons.Outlined.HelpOutline, label = "Ayuda y soporte")

            Spacer(modifier = Modifier.height(12.dp))

            // ── Cerrar sesión ──
            TextButton(
                onClick = { viewModel.signOut(onSignOut) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, tint = ErrorRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cerrar sesión", color = ErrorRed)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Card de soporte ──
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BannerBlueBackground)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "¿Necesitas ayuda?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Nuestro equipo está disponible 24/7 para apoyarte",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { /* TODO */ },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Contactar soporte")
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SettingsItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = TextSecondary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextTertiary)
        }
    }
}
