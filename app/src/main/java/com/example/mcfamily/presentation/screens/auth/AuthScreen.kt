// ── REEMPLAZA presentation/screens/auth/AuthScreen.kt ──
package com.example.mcfamily.presentation.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mcfamily.presentation.components.McPrimaryButton
import com.example.mcfamily.presentation.theme.*

@Composable
fun AuthScreen(
    onAuthenticatedAdult: () -> Unit,
    onAuthenticatedChild: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(state.isAuthenticated, state.isChild) {
        if (state.isAuthenticated) {
            if (state.isChild) onAuthenticatedChild() else onAuthenticatedAdult()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (state.isChildMode) Color(0xFF1565C0) else HomeGradientStart,
                        if (state.isChildMode) Color(0xFF42A5F5) else HomeGradientEnd,
                        if (state.isChildMode) Color(0xFFBBDEFB) else OrangeSoft
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Logo
            Text(if (state.isChildMode) "🌟" else "❤️", fontSize = 52.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (state.isChildMode) "Viaje de Esperanza" else "McCare Family",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                if (state.isChildMode) "Tu mundo de aventuras" else "Cuidado centrado en la familia",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Selector Adulto / Niño ──
            if (state.isLogin) {
                RoleSelector(
                    isChildMode = state.isChildMode,
                    onSelectAdult = { viewModel.setChildMode(false) },
                    onSelectChild = { viewModel.setChildMode(true) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Form card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        if (state.isLogin) "Iniciar sesión" else "Crear cuenta",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    if (!state.isLogin) {
                        OutlinedTextField(
                            value = state.familyName,
                            onValueChange = viewModel::updateFamilyName,
                            label = { Text(if (state.isChildMode) "Tu nombre" else "Nombre de la familia") },
                            leadingIcon = { Icon(Icons.Default.People, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                        // Selector de rol en registro
                        RoleSelector(
                            isChildMode = state.isChildMode,
                            onSelectAdult = { viewModel.setChildMode(false) },
                            onSelectChild = { viewModel.setChildMode(true) }
                        )
                    }

                    OutlinedTextField(
                        value = state.email,
                        onValueChange = viewModel::updateEmail,
                        label = { Text("Correo electrónico") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = state.password,
                        onValueChange = viewModel::updatePassword,
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    if (state.error != null) {
                        Text(
                            state.error!!, color = ErrorRed,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    val buttonColor = if (state.isChildMode) Color(0xFF1565C0) else OrangePrimary
                    McPrimaryButton(
                        text = when {
                            state.isLoading -> "Cargando..."
                            state.isLogin -> "Entrar"
                            else -> "Crear cuenta"
                        },
                        onClick = viewModel::submit,
                        enabled = !state.isLoading,
                        color = buttonColor
                    )

                    TextButton(
                        onClick = viewModel::toggleMode,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (state.isLogin) "¿No tienes cuenta? Regístrate"
                            else "¿Ya tienes cuenta? Inicia sesión",
                            color = buttonColor
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RoleSelector(
    isChildMode: Boolean,
    onSelectAdult: () -> Unit,
    onSelectChild: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RoleOption(
            emoji = "👨‍👩‍👧",
            label = "Adulto",
            selected = !isChildMode,
            onClick = onSelectAdult,
            selectedColor = OrangePrimary,
            modifier = Modifier.weight(1f)
        )
        RoleOption(
            emoji = "⭐",
            label = "Niño/a",
            selected = isChildMode,
            onClick = onSelectChild,
            selectedColor = Color(0xFF1565C0),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RoleOption(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) selectedColor else Color(0xFFE0E0E0),
                shape = RoundedCornerShape(16.dp)
            )
            .background(if (selected) selectedColor.copy(alpha = 0.08f) else Color.White)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 26.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) selectedColor else Color(0xFF757575)
            )
        }
    }
}
