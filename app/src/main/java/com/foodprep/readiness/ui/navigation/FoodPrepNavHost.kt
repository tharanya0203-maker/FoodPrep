package com.foodprep.readiness.ui.navigation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.foodprep.readiness.di.AppContainer
import com.foodprep.readiness.domain.model.PrepCategory
import com.foodprep.readiness.ui.categories.CategoriesScreen
import com.foodprep.readiness.ui.categories.CategoriesViewModel
import com.foodprep.readiness.ui.categories.CategoryDetailScreen
import com.foodprep.readiness.ui.catalog.FoodDatabaseScreen
import com.foodprep.readiness.ui.catalog.FoodDatabaseViewModel
import com.foodprep.readiness.ui.catalog.FoodDetailScreen
import com.foodprep.readiness.ui.checklist.ChecklistScreen
import com.foodprep.readiness.ui.checklist.ChecklistViewModel
import com.foodprep.readiness.ui.dashboard.DashboardScreen
import com.foodprep.readiness.ui.dashboard.DashboardViewModel
import com.foodprep.readiness.ui.pantry.PantryFilterRequest
import com.foodprep.readiness.ui.pantry.PantryScreen
import com.foodprep.readiness.ui.pantry.PantryViewModel
import com.foodprep.readiness.ui.safety.FoodSafetyScreen
import com.foodprep.readiness.ui.search.SearchFavoritesScreen
import com.foodprep.readiness.ui.search.SearchFavoritesTab
import com.foodprep.readiness.ui.search.SearchFavoritesViewModel
import com.foodprep.readiness.ui.settings.AboutScreen
import com.foodprep.readiness.ui.settings.SettingsScreen
import com.foodprep.readiness.ui.settings.SettingsViewModel
import com.foodprep.readiness.ui.water.WaterScreen
import com.foodprep.readiness.ui.water.WaterViewModel

private const val ROUTE_CATEGORIES = "categories"
private const val ROUTE_CATEGORY_DETAIL = "category_detail/{categoryId}"
private const val ROUTE_FOOD_DATABASE = "food_database"
private const val ROUTE_FOOD_DETAIL = "food_detail/{entryId}"
private const val ROUTE_FOOD_SAFETY = "food_safety"
private const val ROUTE_SEARCH_FAVORITES = "search_favorites/{tab}"
private const val ROUTE_ABOUT = "about"

private fun tabIndex(route: String?): Int =
    Screen.entries.indexOfFirst { it.route == route }.takeIf { it >= 0 } ?: 0

@Composable
fun FoodPrepNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var pendingPantryFilter by remember { mutableStateOf<PantryFilterRequest?>(null) }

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
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shadowElevation = 8.dp
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 0.dp
                ) {
                    Screen.entries.forEach { screen ->
                        val selected = currentRoute == screen.route ||
                            (screen == Screen.Dashboard && (
                                currentRoute == ROUTE_CATEGORIES ||
                                    currentRoute == ROUTE_FOOD_DATABASE ||
                                    currentRoute == ROUTE_FOOD_SAFETY ||
                                    currentRoute?.startsWith("search_favorites/") == true ||
                                    currentRoute?.startsWith("category_detail/") == true ||
                                    currentRoute?.startsWith("food_detail/") == true
                                )) ||
                            (screen == Screen.Settings && currentRoute == ROUTE_ABOUT)
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.12f else 1.0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "nav_icon_scale"
                        )
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTab(screen) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.label,
                                    modifier = Modifier.scale(iconScale)
                                )
                            },
                            label = {
                                Text(
                                    text = screen.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                val forward = tabIndex(targetState.destination.route) >= tabIndex(initialState.destination.route)
                fadeIn(animationSpec = tween(220)) +
                    slideInHorizontally(animationSpec = tween(260)) { fullWidth ->
                        if (forward) fullWidth / 10 else -fullWidth / 10
                    }
            },
            exitTransition = {
                val forward = tabIndex(targetState.destination.route) >= tabIndex(initialState.destination.route)
                fadeOut(animationSpec = tween(180)) +
                    slideOutHorizontally(animationSpec = tween(240)) { fullWidth ->
                        if (forward) -fullWidth / 12 else fullWidth / 12
                    }
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220)) +
                    slideInHorizontally(animationSpec = tween(260)) { -it / 10 }
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutHorizontally(animationSpec = tween(240)) { it / 12 }
            }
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
                    onOpenPantryWithFilter = { request ->
                        pendingPantryFilter = request
                        navigateTab(Screen.Pantry)
                    },
                    onNavigateToWater = { navigateTab(Screen.Water) },
                    onNavigateToChecklist = { navigateTab(Screen.Checklist) },
                    onNavigateToSettings = { navigateTab(Screen.Settings) },
                    onOpenCategories = { navController.navigate(ROUTE_CATEGORIES) },
                    onOpenCategoryDetail = { category ->
                        navController.navigate("category_detail/${category.id}")
                    },
                    onOpenFoodDatabase = { navController.navigate(ROUTE_FOOD_DATABASE) },
                    onOpenFoodDetail = { entryId ->
                        navController.navigate("food_detail/$entryId")
                    },
                    onOpenFoodSafety = { navController.navigate(ROUTE_FOOD_SAFETY) },
                    onOpenSearchFavorites = { tab ->
                        navController.navigate("search_favorites/${tab.name}")
                    }
                )
            }

            composable(
                route = ROUTE_SEARCH_FAVORITES,
                arguments = listOf(navArgument("tab") { type = NavType.StringType })
            ) { entry ->
                val tabName = entry.arguments?.getString("tab")
                val initialTab = if (tabName == SearchFavoritesTab.FAVORITES.name) {
                    SearchFavoritesTab.FAVORITES
                } else {
                    SearchFavoritesTab.SEARCH
                }
                val vm: SearchFavoritesViewModel = viewModel(
                    factory = SearchFavoritesViewModel.factory(container.foodPrepRepository)
                )
                SearchFavoritesScreen(
                    viewModel = vm,
                    initialTab = initialTab,
                    onBack = { navController.popBackStack() },
                    onOpenFoodDetail = { entryId ->
                        navController.navigate("food_detail/$entryId")
                    },
                    onOpenPantryItem = { name ->
                        pendingPantryFilter = PantryFilterRequest(query = name)
                        navigateTab(Screen.Pantry)
                    }
                )
            }

            composable(ROUTE_FOOD_DATABASE) {
                val vm: FoodDatabaseViewModel = viewModel(
                    factory = FoodDatabaseViewModel.factory(container.foodPrepRepository)
                )
                FoodDatabaseScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onOpenEntryDetail = { entryId ->
                        navController.navigate("food_detail/$entryId")
                    }
                )
            }

            composable(
                route = ROUTE_FOOD_DETAIL,
                arguments = listOf(navArgument("entryId") { type = NavType.StringType })
            ) { entry ->
                val entryId = entry.arguments?.getString("entryId").orEmpty()
                val vm: FoodDatabaseViewModel = viewModel(
                    factory = FoodDatabaseViewModel.factory(container.foodPrepRepository)
                )
                FoodDetailScreen(
                    entryId = entryId,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onOpenSafetyHub = { navController.navigate(ROUTE_FOOD_SAFETY) }
                )
            }

            composable(ROUTE_FOOD_SAFETY) {
                FoodSafetyScreen(onBack = { navController.popBackStack() })
            }

            composable(ROUTE_CATEGORIES) {
                val vm: CategoriesViewModel = viewModel(
                    factory = CategoriesViewModel.factory(
                        foodPrepRepository = container.foodPrepRepository,
                        settingsRepository = container.settingsRepository,
                        calculator = container.readinessCalculator
                    )
                )
                CategoriesScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onCategorySelected = { category ->
                        navController.navigate("category_detail/${category.id}")
                    },
                    onOpenFoodDatabase = { navController.navigate(ROUTE_FOOD_DATABASE) }
                )
            }

            composable(
                route = ROUTE_CATEGORY_DETAIL,
                arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
            ) { entry ->
                val categoryId = entry.arguments?.getString("categoryId")
                val category = PrepCategory.fromId(categoryId)
                val vm: CategoriesViewModel = viewModel(
                    factory = CategoriesViewModel.factory(
                        foodPrepRepository = container.foodPrepRepository,
                        settingsRepository = container.settingsRepository,
                        calculator = container.readinessCalculator
                    )
                )
                CategoryDetailScreen(
                    category = category,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onOpenInPantry = { foodItem ->
                        pendingPantryFilter = if (foodItem != null) {
                            PantryFilterRequest(query = foodItem.name)
                        } else {
                            PantryFilterRequest(category = category.matchingFoodCategories.firstOrNull())
                        }
                        navigateTab(Screen.Pantry)
                    },
                    onOpenWater = { navigateTab(Screen.Water) },
                    onOpenChecklist = { navigateTab(Screen.Checklist) },
                    onOpenSettings = { navigateTab(Screen.Settings) },
                    onOpenFoodDetail = { entryId ->
                        navController.navigate("food_detail/$entryId")
                    },
                    onOpenFoodSafety = { navController.navigate(ROUTE_FOOD_SAFETY) },
                    onOpenSearchFavorites = { tab ->
                        navController.navigate("search_favorites/${tab.name}")
                    }
                )
            }

            composable(
                route = ROUTE_SEARCH_FAVORITES,
                arguments = listOf(navArgument("tab") { type = NavType.StringType })
            ) { entry ->
                val tabName = entry.arguments?.getString("tab")
                val initialTab = if (tabName == SearchFavoritesTab.FAVORITES.name) {
                    SearchFavoritesTab.FAVORITES
                } else {
                    SearchFavoritesTab.SEARCH
                }
                val vm: SearchFavoritesViewModel = viewModel(
                    factory = SearchFavoritesViewModel.factory(container.foodPrepRepository)
                )
                SearchFavoritesScreen(
                    viewModel = vm,
                    initialTab = initialTab,
                    onBack = { navController.popBackStack() },
                    onOpenFoodDetail = { entryId ->
                        navController.navigate("food_detail/$entryId")
                    },
                    onOpenPantryItem = { name ->
                        pendingPantryFilter = PantryFilterRequest(query = name)
                        navigateTab(Screen.Pantry)
                    }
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
                    pendingFilterRequest = pendingPantryFilter,
                    onConsumeFilterRequest = { pendingPantryFilter = null },
                    onOpenFoodDetail = { entryId ->
                        navController.navigate("food_detail/$entryId")
                    }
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
                ChecklistScreen(
                    viewModel = vm,
                    onOpenFoodSafety = { navController.navigate(ROUTE_FOOD_SAFETY) },
                    onOpenFoodDatabase = { navController.navigate(ROUTE_FOOD_DATABASE) }
                )
            }

            composable(Screen.Settings.route) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.factory(
                        foodPrepRepository = container.foodPrepRepository,
                        settingsRepository = container.settingsRepository,
                        calculator = container.readinessCalculator
                    )
                )
                SettingsScreen(
                    viewModel = vm,
                    onOpenAbout = { navController.navigate(ROUTE_ABOUT) },
                    onOpenCategories = { navController.navigate(ROUTE_CATEGORIES) },
                    onOpenFoodDatabase = { navController.navigate(ROUTE_FOOD_DATABASE) },
                    onOpenSearchFavorites = {
                        navController.navigate("search_favorites/${SearchFavoritesTab.FAVORITES.name}")
                    },
                    onOpenSafetyHub = { navController.navigate(ROUTE_FOOD_SAFETY) }
                )
            }

            composable(ROUTE_ABOUT) {
                AboutScreen(
                    onBack = { navController.popBackStack() },
                    onOpenSafetyHub = { navController.navigate(ROUTE_FOOD_SAFETY) },
                    onOpenFoodDatabase = { navController.navigate(ROUTE_FOOD_DATABASE) },
                    onOpenCategories = { navController.navigate(ROUTE_CATEGORIES) }
                )
            }
        }
    }
}
