package com.foodprep.readiness.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.PrepCategory
import com.foodprep.readiness.domain.model.ReadinessSummary
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import com.foodprep.readiness.ui.categories.visual
import com.foodprep.readiness.ui.components.ExpiryStatusBadge
import com.foodprep.readiness.ui.components.FoodCategoryIllustration
import com.foodprep.readiness.ui.components.FoodPrepHeroIllustration
import com.foodprep.readiness.ui.components.FoodPrepLogo
import com.foodprep.readiness.ui.components.MetricCard
import com.foodprep.readiness.ui.components.ReadinessGauge
import com.foodprep.readiness.ui.components.ResponsiveContainer
import com.foodprep.readiness.ui.pantry.PantryExpiryFilter
import com.foodprep.readiness.ui.pantry.PantryFilterRequest
import com.foodprep.readiness.ui.search.SearchFavoritesTab
import com.foodprep.readiness.ui.theme.BerryWarm
import com.foodprep.readiness.ui.theme.ForestGreen
import com.foodprep.readiness.ui.theme.ForestGreenDeep
import com.foodprep.readiness.ui.theme.FreshGreen
import com.foodprep.readiness.ui.theme.FreshMintSoft
import com.foodprep.readiness.ui.theme.PureWhite
import com.foodprep.readiness.ui.theme.WaterBlueLight
import java.time.LocalTime

private data class PrepGuideline(
    val id: String,
    val title: String,
    val summary: String,
    val details: String,
    val actionLabel: String,
    val destination: GuidelineDestination
)

private enum class GuidelineDestination {
    PANTRY_EXPIRING,
    WATER,
    CHECKLIST,
    PANTRY_ALL
}

private val PreparationGuidelines = listOf(
    PrepGuideline(
        id = "fifo",
        title = "FIFO Stock Rotation",
        summary = "Use earliest-expiring items first to keep reserves fresh.",
        details = "Place newer purchases at the back of each shelf. Audit cans monthly for dents, swelling, rust, or moisture damage, and swap urgent items into weekly meals.",
        actionLabel = "Review expiring food",
        destination = GuidelineDestination.PANTRY_EXPIRING
    ),
    PrepGuideline(
        id = "no_cook",
        title = "72-Hour No-Cook Reserve",
        summary = "Keep ready-to-eat staples accessible during outages.",
        details = "Store nut butter, canned beans/fish, oats, energy bars, and dried fruit together with a heavy-duty manual can opener so your household can eat safely with zero power.",
        actionLabel = "Browse pantry stock",
        destination = GuidelineDestination.PANTRY_ALL
    ),
    PrepGuideline(
        id = "water_safe",
        title = "Safe Water Disinfection",
        summary = "Boil for 1 minute or treat with unscented bleach.",
        details = "When utilities fail, strain cloudy water through clean cloth first. A rolling boil for 1 min (3 min above 2,000 m) is safest; otherwise add 8 drops unscented bleach per gallon and wait 30 minutes.",
        actionLabel = "Open Water guide",
        destination = GuidelineDestination.WATER
    ),
    PrepGuideline(
        id = "power_out",
        title = "Power-Outage Food Safety",
        summary = "Unopened fridge holds ~4 hrs; full freezer ~48 hrs.",
        details = "Keep appliance doors closed and check internal temperature with a thermometer (safe threshold 4°C / 40°F). Eat refrigerated perishables first before dipping into shelf-stable emergency kits.",
        actionLabel = "Check readiness list",
        destination = GuidelineDestination.CHECKLIST
    )
)

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onOpenPantryWithFilter: (PantryFilterRequest) -> Unit,
    onNavigateToWater: () -> Unit,
    onNavigateToChecklist: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenCategoryDetail: (PrepCategory) -> Unit,
    onOpenFoodDatabase: () -> Unit,
    onOpenFoodDetail: (String) -> Unit,
    onOpenFoodSafety: () -> Unit,
    onOpenSearchFavorites: (SearchFavoritesTab) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var expandedGuidelineId by remember { mutableStateOf<String?>(PreparationGuidelines.first().id) }

    if (uiState.isLoading || uiState.summary == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val summary = uiState.summary!!
    val settings = uiState.settings
    val greeting = remember {
        when (LocalTime.now().hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Stay prepared"
        }
    }

    ResponsiveContainer { layout ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = layout.horizontalPadding,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Brand Logo + Welcome Message + Settings shortcut
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        FoodPrepLogo(size = 46.dp)
                        Column {
                            Text(
                                text = "$greeting, welcome to",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "FoodPrep",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { onOpenSearchFavorites(SearchFavoritesTab.FAVORITES) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Saved favorites",
                                tint = BerryWarm
                            )
                        }
                        IconButton(
                            onClick = onNavigateToSettings,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Household settings",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 2. Functional Live Search Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        placeholder = { Text("Search emergency foods, shelves, lots...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = viewModel::clearSearch) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (uiState.searchQuery.isNotBlank()) {
                                    onOpenPantryWithFilter(PantryFilterRequest(query = uiState.searchQuery))
                                }
                            }
                        ),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    AnimatedVisibility(visible = uiState.searchQuery.isNotBlank()) {
                        SearchResultsPreviewCard(
                            query = uiState.searchQuery,
                            results = uiState.searchResults,
                            warningDays = settings.expiryWarningDays,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onOpenItem = { item ->
                                val matchId = viewModel.matchCatalogId(item)
                                if (matchId != null) {
                                    onOpenFoodDetail(matchId)
                                } else {
                                    onOpenPantryWithFilter(PantryFilterRequest(query = item.name))
                                }
                            },
                            onViewAll = {
                                onOpenPantryWithFilter(PantryFilterRequest(query = uiState.searchQuery))
                            }
                        )
                    }
                }
            }

            // 3. Welcome Hero Banner with illustration
            item {
                ForestWelcomeBanner(
                    people = settings.totalPeople,
                    pets = settings.pets,
                    targetDays = settings.targetDays,
                    tier = summary.readinessTier,
                    isCompact = layout.isCompact,
                    onClick = { onOpenPantryWithFilter(PantryFilterRequest()) }
                )
            }

            // 4. Readiness Information Card
            item {
                ReadinessInfoCard(
                    summary = summary,
                    targetDays = settings.targetDays,
                    isCompact = layout.isCompact
                )
            }

            if (summary.expiredCount > 0 || summary.urgentExpiringCount > 0 || summary.overdueWaterCount > 0) {
                item {
                    AttentionAlertBanner(
                        summary = summary,
                        onClick = {
                            onOpenPantryWithFilter(
                                PantryFilterRequest(expiryFilter = PantryExpiryFilter.EXPIRING)
                            )
                        }
                    )
                }
            }

            // Quick Metrics Grid (every card navigates)
            item {
                if (layout.isExpanded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricCard(
                            title = "CALORIES",
                            value = ReadinessCalculator.formatNumber(summary.usableCalories),
                            subtitle = "Goal ${ReadinessCalculator.formatNumber(summary.targetCalories)}",
                            icon = Icons.Rounded.LocalFireDepartment,
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f).clickable { onOpenPantryWithFilter(PantryFilterRequest()) }
                        )
                        MetricCard(
                            title = "WATER",
                            value = ReadinessCalculator.formatVolume(summary.totalWaterLiters, settings.unitSystem),
                            subtitle = "Goal ${ReadinessCalculator.formatVolume(summary.targetWaterLiters, settings.unitSystem)}",
                            icon = Icons.Rounded.WaterDrop,
                            accentColor = WaterBlueLight,
                            modifier = Modifier.weight(1f).clickable { onNavigateToWater() }
                        )
                        MetricCard(
                            title = "PANTRY",
                            value = "${summary.totalFoodItems} items",
                            subtitle = "${ReadinessCalculator.formatOneDecimal(summary.foodDaysCovered)}d food",
                            icon = Icons.Rounded.Inventory2,
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f).clickable { onOpenPantryWithFilter(PantryFilterRequest()) }
                        )
                        MetricCard(
                            title = "CHECKLIST",
                            value = "${summary.completedChecklistCount}/${summary.totalChecklistCount}",
                            subtitle = "${summary.checklistScore}% ready",
                            icon = Icons.Rounded.Checklist,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f).clickable { onNavigateToChecklist() }
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "CALORIES",
                                value = ReadinessCalculator.formatNumber(summary.usableCalories),
                                subtitle = "Goal ${ReadinessCalculator.formatNumber(summary.targetCalories)}",
                                icon = Icons.Rounded.LocalFireDepartment,
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f).clickable { onOpenPantryWithFilter(PantryFilterRequest()) }
                            )
                            MetricCard(
                                title = "WATER",
                                value = ReadinessCalculator.formatVolume(summary.totalWaterLiters, settings.unitSystem),
                                subtitle = "Goal ${ReadinessCalculator.formatVolume(summary.targetWaterLiters, settings.unitSystem)}",
                                icon = Icons.Rounded.WaterDrop,
                                accentColor = WaterBlueLight,
                                modifier = Modifier.weight(1f).clickable { onNavigateToWater() }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "PANTRY",
                                value = "${summary.totalFoodItems} items",
                                subtitle = "${ReadinessCalculator.formatOneDecimal(summary.foodDaysCovered)} days food",
                                icon = Icons.Rounded.Inventory2,
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f).clickable { onOpenPantryWithFilter(PantryFilterRequest()) }
                            )
                            MetricCard(
                                title = "CHECKLIST",
                                value = "${summary.completedChecklistCount}/${summary.totalChecklistCount}",
                                subtitle = "${summary.checklistScore}% ready",
                                icon = Icons.Rounded.Checklist,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f).clickable { onNavigateToChecklist() }
                            )
                        }
                    }
                }
            }

            // 5. Featured Emergency Foods
            if (uiState.featuredItems.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Featured Emergency Foods",
                        actionLabel = "See all",
                        onAction = { onOpenPantryWithFilter(PantryFilterRequest()) }
                    )
                }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(uiState.featuredItems, key = { it.id }) { item ->
                            FeaturedFoodCard(
                                item = item,
                                warningDays = settings.expiryWarningDays,
                                onToggleFavorite = { viewModel.toggleFavorite(item) },
                                onClick = {
                                    val matchId = viewModel.matchCatalogId(item)
                                    if (matchId != null) {
                                        onOpenFoodDetail(matchId)
                                    } else {
                                        onOpenPantryWithFilter(PantryFilterRequest(query = item.name))
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // 6. Food Categories (8 exact preparedness pillars)
            item {
                SectionHeader(
                    title = "Food Categories",
                    actionLabel = "See all 8",
                    onAction = onOpenCategories
                )
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(PrepCategory.entries, key = { it.id }) { prepCategory ->
                        val countText = when (prepCategory) {
                            PrepCategory.DRINKING_WATER -> ReadinessCalculator.formatVolume(summary.totalWaterLiters, settings.unitSystem)
                            PrepCategory.BASIC_SUPPLIES -> "${summary.totalChecklistCount} tasks"
                            PrepCategory.FOOD_STORAGE -> "Storage tips"
                            PrepCategory.MEAL_PLANNING -> "${settings.targetDays}d plan"
                            else -> {
                                val count = prepCategory.matchingFoodCategories.sumOf { uiState.categoryCounts[it] ?: 0 }
                                "$count item${if (count == 1) "" else "s"}"
                            }
                        }
                        PrepCategoryPreviewCard(
                            category = prepCategory,
                            badgeText = countText,
                            onClick = { onOpenCategoryDetail(prepCategory) }
                        )
                    }
                }
            }

            // 7. Favorites Preview
            item {
                SectionHeader(
                    title = "Favorites Preview",
                    actionLabel = "View all",
                    onAction = { onOpenSearchFavorites(SearchFavoritesTab.FAVORITES) }
                )
            }
            item {
                FavoritesPreviewSection(
                    favorites = uiState.favoriteItems,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onOpenFavorite = { item ->
                        val matchId = viewModel.matchCatalogId(item)
                        if (matchId != null) {
                            onOpenFoodDetail(matchId)
                        } else {
                            onOpenPantryWithFilter(PantryFilterRequest(query = item.name))
                        }
                    },
                    onBrowsePantry = { onOpenPantryWithFilter(PantryFilterRequest()) }
                )
            }

            // 8. Preparation Guidelines (expandable + actionable links)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenFoodDatabase),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Offline Food Database (32 Items)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Storage, shelf-life conditions, prep steps, gear, allergens & dietary tags",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open food database",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenFoodSafety),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Food Safety & Prep Hub",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Hygiene, contamination, allergens, power outages & meal prep guides",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open food safety hub",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Preparation Guidelines",
                    actionLabel = "Checklist",
                    onAction = onNavigateToChecklist
                )
            }
            items(PreparationGuidelines, key = { it.id }) { guideline ->
                GuidelineCard(
                    guideline = guideline,
                    expanded = expandedGuidelineId == guideline.id,
                    onToggleExpand = {
                        expandedGuidelineId = if (expandedGuidelineId == guideline.id) null else guideline.id
                    },
                    onActionClick = {
                        when (guideline.destination) {
                            GuidelineDestination.PANTRY_EXPIRING -> onOpenPantryWithFilter(
                                PantryFilterRequest(expiryFilter = PantryExpiryFilter.EXPIRING)
                            )
                            GuidelineDestination.PANTRY_ALL -> onOpenPantryWithFilter(PantryFilterRequest())
                            GuidelineDestination.WATER -> onNavigateToWater()
                            GuidelineDestination.CHECKLIST -> onNavigateToChecklist()
                        }
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        TextButton(onClick = onAction) {
            Text(text = actionLabel)
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SearchResultsPreviewCard(
    query: String,
    results: List<FoodItem>,
    warningDays: Int,
    onToggleFavorite: (FoodItem) -> Unit,
    onOpenItem: (FoodItem) -> Unit,
    onViewAll: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (results.isEmpty()) {
                Text(
                    text = "No stocked foods match \"$query\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(4.dp)
                )
            } else {
                results.take(3).forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenItem(item) }
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FoodCategoryIllustration(category = item.category, size = 40.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${ReadinessCalculator.formatQuantity(item.quantity)} ${item.unit} · ${item.storageLocation.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ExpiryStatusBadge(status = item.expiryStatus(warningWindowDays = warningDays))
                        IconButton(onClick = { onToggleFavorite(item) }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Toggle favorite",
                                tint = if (item.isFavorite) BerryWarm else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                TextButton(
                    onClick = onViewAll,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Open all ${results.size} result${if (results.size == 1) "" else "s"} in Pantry")
                }
            }
        }
    }
}

@Composable
private fun ForestWelcomeBanner(
    people: Int,
    pets: Int,
    targetDays: Int,
    tier: String,
    isCompact: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(ForestGreenDeep, ForestGreen, FreshGreen)))
            .clickable(onClick = onClick)
            .padding(horizontal = if (isCompact) 16.dp else 20.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PureWhite.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${tier.uppercase()} · ${targetDays}-DAY GOAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = FreshMintSoft
                    )
                }
                Text(
                    text = "Your pantry at a glance",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Text(
                    text = "$people ${if (people == 1) "person" else "people"}" +
                        (if (pets > 0) " · $pets pet${if (pets == 1) "" else "s"}" else "") +
                        " · Tap to manage food reserves",
                    style = MaterialTheme.typography.bodySmall,
                    color = FreshMintSoft.copy(alpha = 0.92f)
                )
            }
            FoodPrepHeroIllustration(
                modifier = Modifier.size(
                    width = if (isCompact) 100.dp else 128.dp,
                    height = if (isCompact) 88.dp else 108.dp
                )
            )
        }
    }
}

@Composable
private fun ReadinessInfoCard(
    summary: ReadinessSummary,
    targetDays: Int,
    isCompact: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isCompact) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ReadinessGauge(
                        score = summary.overallScore,
                        tierLabel = summary.readinessTier,
                        size = 136.dp,
                        strokeWidth = 12.dp
                    )
                    ReadinessBreakdownColumn(summary = summary, modifier = Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    ReadinessGauge(
                        score = summary.overallScore,
                        tierLabel = summary.readinessTier,
                        size = 138.dp,
                        strokeWidth = 13.dp
                    )
                    ReadinessBreakdownColumn(summary = summary, modifier = Modifier.weight(1f))
                }
            }
            Text(
                text = "Readiness score calculated offline against your $targetDays-day emergency horizon.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReadinessBreakdownColumn(
    summary: ReadinessSummary,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Column {
            Text(
                text = "ESTIMATED AUTONOMY",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "${ReadinessCalculator.formatOneDecimal(summary.estimatedSurvivalDays)} days",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Limit: ${summary.limitingFactor}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        ScoreBarRow(label = "Food (40%)", score = summary.foodScore)
        ScoreBarRow(label = "Water (30%)", score = summary.waterScore)
        ScoreBarRow(label = "Checklist (20%)", score = summary.checklistScore)
        ScoreBarRow(label = "Freshness (10%)", score = summary.freshnessScore)
    }
}

@Composable
private fun ScoreBarRow(label: String, score: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = "$score%", style = MaterialTheme.typography.labelSmall)
        }
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

@Composable
private fun FeaturedFoodCard(
    item: FoodItem,
    warningDays: Int,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(196.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                FoodCategoryIllustration(category = item.category, size = 54.dp)
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (item.isFavorite) "Remove from favorites" else "Save to favorites",
                        tint = if (item.isFavorite) BerryWarm else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${ReadinessCalculator.formatQuantity(item.quantity)} ${item.unit} · ${ReadinessCalculator.formatNumber(item.totalCalories)} kcal",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            ExpiryStatusBadge(status = item.expiryStatus(warningWindowDays = warningDays))
        }
    }
}

@Composable
private fun PrepCategoryPreviewCard(
    category: PrepCategory,
    badgeText: String,
    onClick: () -> Unit
) {
    val visual = category.visual()
    Card(
        modifier = Modifier
            .width(166.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(visual.container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.tint,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1
                    )
                }
            }
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = category.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FavoritesPreviewSection(
    favorites: List<FoodItem>,
    onToggleFavorite: (FoodItem) -> Unit,
    onOpenFavorite: (FoodItem) -> Unit,
    onBrowsePantry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.large
    ) {
        if (favorites.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = BerryWarm,
                    modifier = Modifier.size(30.dp)
                )
                Text(text = "No favorites saved yet", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Tap the heart on any emergency food to pin it here for quick access.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = onBrowsePantry) {
                    Text("Browse Pantry")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                favorites.take(3).forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenFavorite(item) }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FoodCategoryIllustration(category = item.category, size = 44.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${ReadinessCalculator.formatQuantity(item.quantity)} ${item.unit} · ${ReadinessCalculator.formatNumber(item.totalCalories)} kcal · ${item.storageLocation.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(item) }) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Remove from favorites",
                                tint = BerryWarm
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidelineCard(
    guideline: PrepGuideline,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onActionClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = guideline.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = guideline.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse guideline" else "Expand guideline",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = guideline.details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    TextButton(
                        onClick = onActionClick,
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    ) {
                        Text(guideline.actionLabel)
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AttentionAlertBanner(
    summary: ReadinessSummary,
    onClick: () -> Unit
) {
    val isCritical = summary.expiredCount > 0
    val containerColor = if (isCritical) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = if (isCritical) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }

    val messageParts = buildList {
        if (summary.expiredCount > 0) add("${summary.expiredCount} expired")
        if (summary.urgentExpiringCount > 0) add("${summary.urgentExpiringCount} expiring soon")
        if (summary.overdueWaterCount > 0) add("${summary.overdueWaterCount} water rotation due")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = contentColor)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isCritical) "Rotation Needed" else "Upcoming Expirations",
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor
                )
                Text(
                    text = messageParts.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor
                )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Review items", tint = contentColor)
        }
    }
}
