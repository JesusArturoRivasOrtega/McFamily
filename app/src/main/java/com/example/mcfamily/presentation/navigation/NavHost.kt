// ── REEMPLAZA presentation/navigation/NavHost.kt ──
package com.example.mcfamily.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mcfamily.domain.model.GameType
import com.example.mcfamily.presentation.child.navigation.ChildNavHost
import com.example.mcfamily.presentation.screens.agenda.AgendaScreen
import com.example.mcfamily.presentation.screens.auth.AuthScreen
import com.example.mcfamily.presentation.screens.chatbot.ChatbotScreen
import com.example.mcfamily.presentation.screens.home.HomeScreen
import com.example.mcfamily.presentation.screens.memorama.MemoramaScreen
import com.example.mcfamily.presentation.screens.memory.MemoryScreen
import com.example.mcfamily.presentation.screens.minigames.MinigamesScreen
import com.example.mcfamily.presentation.screens.profile.ProfileScreen
import com.example.mcfamily.presentation.screens.resources.ResourcesScreen
import com.example.mcfamily.presentation.screens.tictactoe.TicTacToeScreen
import com.example.mcfamily.presentation.screens.timbiriche.TimbiricheScreen
import com.example.mcfamily.presentation.screens.wellness.WellnessScreen
import com.example.mcfamily.presentation.theme.*

// Rutas top-level
private const val ROUTE_AUTH   = "auth"
private const val ROUTE_ADULT  = "adult"
private const val ROUTE_CHILD  = "child"

@Composable
fun McFamilyNavHost(startAuthenticated: Boolean = false, startAsChild: Boolean = false) {
    val rootNav = rememberNavController()

    val start = when {
        startAuthenticated && startAsChild -> ROUTE_CHILD
        startAuthenticated -> ROUTE_ADULT
        else -> ROUTE_AUTH
    }

    NavHost(navController = rootNav, startDestination = start) {

        // ── Auth ──
        composable(ROUTE_AUTH) {
            AuthScreen(
                onAuthenticatedAdult = {
                    rootNav.navigate(ROUTE_ADULT) { popUpTo(ROUTE_AUTH) { inclusive = true } }
                },
                onAuthenticatedChild = {
                    rootNav.navigate(ROUTE_CHILD) { popUpTo(ROUTE_AUTH) { inclusive = true } }
                }
            )
        }

        // ── Adulto ──
        composable(ROUTE_ADULT) {
            AdultNavHost(
                onSignOut = {
                    rootNav.navigate(ROUTE_AUTH) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        // ── Niño ──
        composable(ROUTE_CHILD) {
            ChildNavHost(
                onSignOut = {
                    rootNav.navigate(ROUTE_AUTH) { popUpTo(0) { inclusive = true } }
                }
            )
        }
    }
}

// ────────────────────────────────
// Nav graph para el ADULTO
// ────────────────────────────────
@Composable
private fun AdultNavHost(onSignOut: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val bottomBarRoutes = bottomNavItems.map { it.route }
    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = SurfaceWhite, tonalElevation = 8.dp) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true; restoreState = true
                                }
                            },
                            icon = { Icon(if (selected) item.selectedIcon else item.unselectedIcon, item.label) },
                            label = { Text(item.label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NavActive, selectedTextColor = NavActive,
                                unselectedIconColor = NavInactive, unselectedTextColor = NavInactive,
                                indicatorColor = OrangeSoft
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = Screen.Home.route, modifier = Modifier.padding(innerPadding)) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToWellness = { navController.navigate(Screen.Wellness.route) },
                    onNavigateToAgenda   = { navController.navigate(Screen.Agenda.route) },
                    onNavigateToMemory   = { navController.navigate(Screen.Memory.route) },
                    onNavigateToChatbot  = { navController.navigate(Screen.Chatbot.route) },
                    onNavigateToResources= { navController.navigate(Screen.Resources.route) },
                    onNavigateToMinigames= { navController.navigate(Screen.Minigames.route) }
                )
            }
            composable(Screen.Wellness.route) { WellnessScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Agenda.route)   { AgendaScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Memory.route)   { MemoryScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Profile.route)  { ProfileScreen(onSignOut = onSignOut) }
            composable(Screen.Chatbot.route)  { ChatbotScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Resources.route){ ResourcesScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Minigames.route) {
                MinigamesScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToGame = { roomId, gameType, isHost ->
                        val route = when (gameType) {
                            GameType.TIC_TAC_TOE -> "tictactoe/$roomId/$isHost"
                            GameType.TIMBIRICHE   -> "timbiriche/$roomId/$isHost"
                            GameType.MEMORAMA     -> "memorama/$roomId/$isHost"
                        }
                        navController.navigate(route)
                    }
                )
            }
            composable("tictactoe/{roomId}/{isHost}",
                arguments = listOf(navArgument("roomId"){type=NavType.StringType}, navArgument("isHost"){type=NavType.BoolType})
            ) { bs ->
                TicTacToeScreen(roomId = bs.arguments!!.getString("roomId")!!, isHost = bs.arguments!!.getBoolean("isHost"), onBack = { navController.popBackStack() })
            }
            composable("timbiriche/{roomId}/{isHost}",
                arguments = listOf(navArgument("roomId"){type=NavType.StringType}, navArgument("isHost"){type=NavType.BoolType})
            ) { bs ->
                TimbiricheScreen(roomId = bs.arguments!!.getString("roomId")!!, isHost = bs.arguments!!.getBoolean("isHost"), onBack = { navController.popBackStack() })
            }
            composable("memorama/{roomId}/{isHost}",
                arguments = listOf(navArgument("roomId"){type=NavType.StringType}, navArgument("isHost"){type=NavType.BoolType})
            ) { bs ->
                MemoramaScreen(roomId = bs.arguments!!.getString("roomId")!!, isHost = bs.arguments!!.getBoolean("isHost"), onBack = { navController.popBackStack() })
            }
        }
    }
}
