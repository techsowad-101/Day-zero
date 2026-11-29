package com.example

import android.app.Application
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.StreakRepository
import com.example.ui.StreakViewModel
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NewStreakScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.StreakUpTheme

const val ROUTE_HOME = "home"
const val ROUTE_NEW_STREAK = "new_streak"
const val ROUTE_HISTORY = "history"
const val ROUTE_ACHIEVEMENTS = "achievements"
const val ROUTE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            StreakUpTheme {
                StreakUpApp()
            }
        }
    }
}

@Composable
fun StreakUpApp() {
    val currentUserId = "local_user"
    val streakViewModel: StreakViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY] as? Application) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                StreakViewModel(
                    repository = StreakRepository(app),
                    currentUserId = currentUserId,
                )
            }
        },
    )

    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME,
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(
                viewModel = streakViewModel,
                onNavigateToNewStreak = { navController.navigate(ROUTE_NEW_STREAK) },
                onNavigateToHistory = { navController.navigate(ROUTE_HISTORY) },
                onNavigateToAchievements = { navController.navigate(ROUTE_ACHIEVEMENTS) },
                onNavigateToSettings = { navController.navigate(ROUTE_SETTINGS) },
            )
        }
        composable(ROUTE_NEW_STREAK) {
            NewStreakScreen(
                viewModel = streakViewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable(ROUTE_HISTORY) {
            HistoryScreen(
                viewModel = streakViewModel,
                onNavigateHome = { navController.navigate(ROUTE_HOME) { popUpTo(ROUTE_HOME) { inclusive = true } } },
                onNavigateNewStreak = { navController.navigate(ROUTE_NEW_STREAK) { popUpTo(ROUTE_HOME) } },
                onNavigateHistory = { },
                onNavigateAchievements = { navController.navigate(ROUTE_ACHIEVEMENTS) { popUpTo(ROUTE_HOME) } },
                onNavigateSettings = { navController.navigate(ROUTE_SETTINGS) { popUpTo(ROUTE_HOME) } },
            )
        }
        composable(ROUTE_ACHIEVEMENTS) {
            AchievementsScreen(
                viewModel = streakViewModel,
                onNavigateHome = { navController.navigate(ROUTE_HOME) { popUpTo(ROUTE_HOME) { inclusive = true } } },
                onNavigateNewStreak = { navController.navigate(ROUTE_NEW_STREAK) { popUpTo(ROUTE_HOME) } },
                onNavigateHistory = { navController.navigate(ROUTE_HISTORY) { popUpTo(ROUTE_HOME) } },
                onNavigateAchievements = { },
                onNavigateSettings = { navController.navigate(ROUTE_SETTINGS) { popUpTo(ROUTE_HOME) } },
            )
        }
        composable(ROUTE_SETTINGS) {
            SettingsScreen(
                viewModel = streakViewModel,
                onNavigateHome = { navController.navigate(ROUTE_HOME) { popUpTo(ROUTE_HOME) { inclusive = true } } },
                onNavigateNewStreak = { navController.navigate(ROUTE_NEW_STREAK) { popUpTo(ROUTE_HOME) } },
                onNavigateHistory = { navController.navigate(ROUTE_HISTORY) { popUpTo(ROUTE_HOME) } },
                onNavigateAchievements = { navController.navigate(ROUTE_ACHIEVEMENTS) { popUpTo(ROUTE_HOME) } },
                onNavigateSettings = { },
            )
        }
    }
}
