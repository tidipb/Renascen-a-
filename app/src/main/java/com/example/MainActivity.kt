package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainApp(viewModel = viewModel)
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : Screen("dashboard", "Início", Icons.Default.Home)
    object Squad : Screen("squad", "Elenco", Icons.Default.Groups)
    object Matches : Screen("matches", "Partidas", Icons.Default.SportsSoccer)
    object Rankings : Screen("rankings", "Rankings", Icons.Default.Leaderboard)
    object Tools : Screen("tools", "Gestão", Icons.Default.AdminPanelSettings)
}

@Composable
fun MainApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val items = listOf(
        Screen.Dashboard,
        Screen.Squad,
        Screen.Matches,
        Screen.Rankings,
        Screen.Tools
    )

    val showBottomBar = currentRoute in items.map { it.route }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToSquad = { navController.navigate(Screen.Squad.route) },
                    onNavigateToMatches = { navController.navigate(Screen.Matches.route) },
                    onNavigateToRankings = { navController.navigate(Screen.Rankings.route) },
                    onNavigateToCalendar = { navController.navigate("calendar") },
                    onNavigateToNews = { navController.navigate("news") },
                    onNavigateToGallery = { navController.navigate("gallery") },
                    onNavigateToMuseum = { navController.navigate("museum") },
                    onNavigateToTools = { navController.navigate(Screen.Tools.route) },
                    onSelectMatch = { matchId -> navController.navigate("match_detail/$matchId") }
                )
            }
            composable(Screen.Squad.route) {
                SquadScreen(
                    viewModel = viewModel,
                    onSelectAthlete = { athleteId -> navController.navigate("athlete_detail/$athleteId") }
                )
            }
            composable(Screen.Matches.route) {
                MatchesScreen(
                    viewModel = viewModel,
                    onSelectMatch = { matchId -> navController.navigate("match_detail/$matchId") }
                )
            }
            composable(Screen.Rankings.route) {
                RankingsScreen(viewModel = viewModel)
            }
            composable(Screen.Tools.route) {
                ToolsHubScreen(
                    viewModel = viewModel,
                    onNavigateToLineup = { navController.navigate("lineup_builder") }
                )
            }

            // Sub-screens
            composable(
                route = "athlete_detail/{athleteId}",
                arguments = listOf(navArgument("athleteId") { type = NavType.LongType })
            ) { backStackEntry ->
                val athleteId = backStackEntry.arguments?.getLong("athleteId") ?: 0L
                AthleteDetailScreen(
                    athleteId = athleteId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenDigitalCard = { id -> navController.navigate(Screen.Tools.route) }
                )
            }

            composable(
                route = "match_detail/{matchId}",
                arguments = listOf(navArgument("matchId") { type = NavType.LongType })
            ) { backStackEntry ->
                val matchId = backStackEntry.arguments?.getLong("matchId") ?: 0L
                MatchDetailScreen(
                    matchId = matchId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("lineup_builder") {
                LineupBuilderScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("calendar") {
                CalendarScreen(viewModel = viewModel)
            }

            composable("news") {
                NewsScreen(viewModel = viewModel)
            }

            composable("gallery") {
                NewsScreen(viewModel = viewModel) // fallback or gallery
            }

            composable("museum") {
                MuseumScreen(viewModel = viewModel)
            }
        }
    }
}
