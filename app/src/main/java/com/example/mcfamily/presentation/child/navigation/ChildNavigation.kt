package com.example.mcfamily.presentation.child.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class ChildScreen(val route: String) {
    object Home    : ChildScreen("child_home")
    object Games   : ChildScreen("child_games")
    object Drawing : ChildScreen("child_drawing")
    object Diary   : ChildScreen("child_diary")

    // Juegos multijugador (comparten implementación con adulto)
    object TicTacToe  : ChildScreen("child_ttt/{roomId}/{isHost}")
    object Timbiriche  : ChildScreen("child_tmb/{roomId}/{isHost}")
    object ChildMemo  : ChildScreen("child_mem/{roomId}/{isHost}")
}

data class ChildNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val emoji: String
)

val childNavItems = listOf(
    ChildNavItem("Inicio",  ChildScreen.Home.route,    Icons.Filled.Home,       Icons.Outlined.Home,        "🏠"),
    ChildNavItem("Juegos",  ChildScreen.Games.route,   Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "🎮"),
    ChildNavItem("Dibujo",  ChildScreen.Drawing.route, Icons.Filled.Draw,       Icons.Outlined.Draw,         "🎨"),
    ChildNavItem("Logros",  ChildScreen.Diary.route,   Icons.Filled.EmojiEvents,Icons.Outlined.EmojiEvents,  "🏆"),
)
