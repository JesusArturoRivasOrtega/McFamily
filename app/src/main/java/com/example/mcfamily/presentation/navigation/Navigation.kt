package com.example.mcfamily.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Auth      : Screen("auth")
    object Home      : Screen("home")
    object Wellness  : Screen("wellness")
    object Agenda    : Screen("agenda")
    object Memory    : Screen("memory")
    object Profile   : Screen("profile")
    object Chatbot   : Screen("chatbot")
    object Resources : Screen("resources")
    // ── Minijuegos (nuevas rutas necesarias) ──
    object Minigames  : Screen("minigames")
    object TicTacToe  : Screen("tictactoe/{roomId}/{isHost}")
    object Timbiriche : Screen("timbiriche/{roomId}/{isHost}")
    object Memorama   : Screen("memorama/{roomId}/{isHost}")
}

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("Inicio",    Screen.Home.route,     Icons.Filled.Home,          Icons.Outlined.Home),
    BottomNavItem("Bienestar", Screen.Wellness.route, Icons.Filled.MonitorHeart,  Icons.Outlined.MonitorHeart),
    BottomNavItem("Agenda",    Screen.Agenda.route,   Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    BottomNavItem("Memoria",   Screen.Memory.route,   Icons.Filled.Favorite,      Icons.Outlined.FavoriteBorder),
    BottomNavItem("Perfil",    Screen.Profile.route,  Icons.Filled.Person,        Icons.Outlined.Person)
)
