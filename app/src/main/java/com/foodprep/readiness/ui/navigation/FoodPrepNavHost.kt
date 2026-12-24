package com.foodprep.readiness.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.foodprep.readiness.di.AppContainer
import com.foodprep.readiness.ui.checklist.ChecklistScreen
import com.foodprep.readiness.ui.checklist.ChecklistViewModel
import com.foodprep.readiness.ui.dashboard.DashboardScreen
import com.foodprep.readiness.ui.dashboard.DashboardViewModel
import com.foodprep.readiness.ui.pantry.PantryScreen
import com.foodprep.readiness.ui.pantry.PantryViewModel
import com.foodprep.readiness.ui.settings.SettingsScreen
import com.foodprep.readiness.ui.settings.SettingsViewModel
import com.foodprep.readiness.ui.water.WaterScreen
import com.foodprep.readiness.ui.water.WaterViewModel

@Composable
fun FoodPrepNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var pendingExpiringFilter by remember { mutableStateOf(false) }

    fun navigateTab(screen: Screen) {
        navController.navigate(screen.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateTab(screen) },
                        icon = {
                            Icon(
                                imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.label
                            )
                        },
                        label = { Text(screen.label) }
                    )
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
                val vm: DashboardViewModel = viewModel(
                    factory = DashboardViewModel.factory(
                        foodPrepRepository = container.foodPrepRepository,
                        settingsRepository = container.settingsRepository,
                        calculator = container.readinessCalculator
                    )
                )
                DashboardScreen(
                    viewModel = vm,
                    onNavigateToPantry = { filterExpiring ->
                        pendingExpiringFilter = filterExpiring
                        navigateTab(Screen.Pantry)
                    },
                    onNavigateToWater = { navigateTab(Screen.Water) },
                    onNavigateToChecklist = { navigateTab(Screen.Checklist) }
                )
            }

            composable(Screen.Pantry.route) {
                val vm: PantryViewModel = viewModel(
                    factory = PantryViewModel.factory(
                        repository = container.foodPrepRepository,
                        settingsRepository = container.settingsRepository
                    )
                )
                PantryScreen(
                    viewModel = vm,
                    initialExpiringOnly = pendingExpiringFilter,
                    onConsumeInitialFilter = { pendingExpiringFilter = false }
                )
            }

            composable(Screen.Water.route) {
                val vm: WaterViewModel = viewModel(
                    factory = WaterViewModel.factory(
                        repository = container.foodPrepRepository,
                        settingsRepository = container.settingsRepository
                    )
                )
                WaterScreen(viewModel = vm)
            }

            composable(Screen.Checklist.route) {
                val vm: ChecklistViewModel = viewModel(
                    factory = ChecklistViewModel.factory(container.foodPrepRepository)
                )
                ChecklistScreen(viewModel = vm)
            }

            composable(Screen.Settings.route) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.factory(
                        foodPrepRepository = container.foodPrepRepository,
                        settingsRepository = container.settingsRepository,
                        calculator = container.readinessCalculator
                    )
                )
                SettingsScreen(viewModel = vm)
            }
        }
    }
}
