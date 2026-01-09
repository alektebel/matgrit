package com.matgrit

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.matgrit.data.UserPreferencesRepository
import com.matgrit.data.database.AppDatabase
import com.matgrit.data.repository.TestSessionRepository
import com.matgrit.ui.progress.ProgressScreen
import com.matgrit.ui.progress.ProgressViewModel
import com.matgrit.ui.settings.SettingsScreen
import com.matgrit.ui.settings.SettingsViewModel
import com.matgrit.ui.test.TestScreen
import com.matgrit.ui.test.TestViewModel
import com.matgrit.ui.theme.MatgritTheme

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Test : Screen("test", "Test", Icons.Default.PlayArrow)
    object Progress : Screen("progress", "Progress", Icons.Default.TrendingUp)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@Composable
fun MatgritApp(
    database: AppDatabase,
    preferencesRepository: UserPreferencesRepository
) {
    MatgritTheme {
        val navController = rememberNavController()
        val repository = remember { TestSessionRepository(database.testSessionDao()) }

        // ViewModels - in production, use proper DI
        val testViewModel = remember { TestViewModel(repository) }
        val progressViewModel = remember { ProgressViewModel(repository) }
        val settingsViewModel = remember { SettingsViewModel(preferencesRepository) }

        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    listOf(Screen.Test, Screen.Progress, Screen.Settings).forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    // Pop up to the start destination
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    // Avoid multiple copies
                                    launchSingleTop = true
                                    // Restore state when reselecting
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Test.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Test.route) {
                    TestScreen(viewModel = testViewModel)
                }
                composable(Screen.Progress.route) {
                    ProgressScreen(viewModel = progressViewModel)
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(viewModel = settingsViewModel)
                }
            }
        }
    }
}
