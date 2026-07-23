package com.example.mcfamily.presentation.child.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination   // ← import correcto
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mcfamily.domain.model.GameType
import com.example.mcfamily.presentation.child.screens.diary.ChildDiaryScreen
import com.example.mcfamily.presentation.child.screens.drawing.ChildDrawingScreen
import com.example.mcfamily.presentation.child.screens.games.ChildGamesScreen
import com.example.mcfamily.presentation.child.screens.home.ChildHomeScreen
import com.example.mcfamily.presentation.child.theme.*
import com.example.mcfamily.presentation.screens.memorama.MemoramaScreen
import com.example.mcfamily.presentation.screens.tictactoe.TicTacToeScreen
import com.example.mcfamily.presentation.screens.timbiriche.TimbiricheScreen

@Composable
fun ChildNavHost(onSignOut: () -> Unit) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val bottomRoutes = childNavItems.map { it.route }
    val showBottom = currentRoute in bottomRoutes

    Scaffold(
        containerColor = ChildBg,
        bottomBar = {
            if (showBottom) {
                NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                    childNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick  = {
                                navController.navigate(item.route) {
                                    // ← uso directo del companion, sin extensiones propias
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState    = true
                                }
                            },
                            icon  = { Text(item.emoji, fontSize = if (selected) 22.sp else 18.sp) },
                            label = {
                                Text(
                                    item.label,
                                    fontSize   = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedTextColor   = ChildBlue,
                                unselectedTextColor = ChildTextSecondary,
                                indicatorColor      = ChildBlueSoft
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = ChildScreen.Home.route,
            modifier         = Modifier.padding(innerPadding)
        ) {
            composable(ChildScreen.Home.route) {
                ChildHomeScreen(
                    onNavigateToGames   = { navController.navigate(ChildScreen.Games.route) },
                    onNavigateToDrawing = { navController.navigate(ChildScreen.Drawing.route) },
                    onSignOut           = onSignOut
                )
            }

            composable(ChildScreen.Games.route) {
                ChildGamesScreen(
                    onBack           = { navController.popBackStack() },
                    onNavigateToGame = { roomId: String, gameType: GameType, isHost: Boolean ->
                        val route = when (gameType) {
                            GameType.TIC_TAC_TOE -> "child_ttt/$roomId/$isHost"
                            GameType.TIMBIRICHE   -> "child_tmb/$roomId/$isHost"
                            GameType.MEMORAMA     -> "child_mem/$roomId/$isHost"
                        }
                        navController.navigate(route)
                    }
                )
            }

            composable(ChildScreen.Drawing.route) {
                ChildDrawingScreen(onBack = { navController.popBackStack() })
            }

            composable(ChildScreen.Diary.route) {
                ChildDiaryScreen(onBack = { navController.popBackStack() })
            }

            // ── Juegos multijugador ──
            composable(
                route     = "child_ttt/{roomId}/{isHost}",
                arguments = listOf(
                    navArgument("roomId") { type = NavType.StringType },
                    navArgument("isHost") { type = NavType.BoolType }
                )
            ) { bs ->
                TicTacToeScreen(
                    roomId = bs.arguments!!.getString("roomId")!!,
                    isHost = bs.arguments!!.getBoolean("isHost"),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route     = "child_tmb/{roomId}/{isHost}",
                arguments = listOf(
                    navArgument("roomId") { type = NavType.StringType },
                    navArgument("isHost") { type = NavType.BoolType }
                )
            ) { bs ->
                TimbiricheScreen(
                    roomId = bs.arguments!!.getString("roomId")!!,
                    isHost = bs.arguments!!.getBoolean("isHost"),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route     = "child_mem/{roomId}/{isHost}",
                arguments = listOf(
                    navArgument("roomId") { type = NavType.StringType },
                    navArgument("isHost") { type = NavType.BoolType }
                )
            ) { bs ->
                MemoramaScreen(
                    roomId = bs.arguments!!.getString("roomId")!!,
                    isHost = bs.arguments!!.getBoolean("isHost"),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
    // ← SIN funciones de extensión propias — esas causaban el error de recursión
}
