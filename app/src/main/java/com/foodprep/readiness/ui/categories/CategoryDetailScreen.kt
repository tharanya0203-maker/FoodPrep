package com.foodprep.readiness.ui.categories

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodprep.readiness.domain.model.CategoryGuideEntry
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.PrepCategory
import com.foodprep.readiness.domain.model.PrepCategoryCatalog
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import com.foodprep.readiness.ui.components.EmptyStateCard
import com.foodprep.readiness.ui.components.ExpiryStatusBadge
import com.foodprep.readiness.ui.components.FoodCategoryIllustration
import com.foodprep.readiness.ui.components.ResponsiveContainer
import com.foodprep.readiness.ui.theme.BerryWarm
import com.foodprep.readiness.ui.theme.ForestGreen
import com.foodprep.readiness.ui.theme.FreshGreen
import com.foodprep.readiness.ui.theme.FreshMintSoft
import com.foodprep.readiness.ui.theme.PureWhite
import com.foodprep.readiness.ui.theme.WaterBlueLight
import com.foodprep.readiness.ui.theme.WaterSoftLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    category: PrepCategory,
    viewModel: CategoriesViewModel,
    onBack: () -> Unit,
    onOpenInPantry: (FoodItem?) -> Unit,
    onOpenWater: () -> Unit,
    onOpenChecklist: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFoodDetail: (String) -> Unit,
    onOpenFoodSafety: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val visual = category.visual()
    val guideEntries = PrepCategoryCatalog.entriesFor(category)
    val matchingFoods = uiState.foodItemsFor(category)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = category.shortTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        ResponsiveContainer(modifier = Modifier.padding(innerPadding)) { layout ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = layout.horizontalPadding,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero header card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .background(Brush.linearGradient(listOf(ForestGreen, FreshGreen)))
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(PureWhite.copy(alpha = 0.94f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = visual.icon,
                                    contentDescription = null,
                                    tint = visual.tint,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = uiState.liveCountLabel(category).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FreshMintSoft
                                )
                                Text(
                                    text = category.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite
                                )
                                Text(
                                    text = category.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FreshMintSoft.copy(alpha = 0.94f)
                                )
                            }
                        }
                    }
                }

                // Category-specific live data section
                when (category) {
                    PrepCategory.DRINKING_WATER -> {
                        item {
                            Text("Your Water Reserves", style = MaterialTheme.typography.titleMedium)
                        }
                        if (uiState.waterEntries.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.WaterDrop,
                                    title = "No water entries logged yet",
                                    message = "Open the Water tab to track cases, jugs, and rotation dates."
                                )
                            }
                        } else {
                            items(uiState.waterEntries, key = { it.id }) { entry ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onOpenWater),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(WaterSoftLight),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = WaterBlueLight)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(entry.label, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${entry.sourceType.displayName} · ${ReadinessCalculator.formatVolume(entry.totalLiters, uiState.settings.unitSystem)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                                    }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = onOpenWater,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Manage Drinking Water")
                            }
                        }
                    }

                    PrepCategory.BASIC_SUPPLIES -> {
                        item {
                            Text("Your Supplies & Tasks", style = MaterialTheme.typography.titleMedium)
                        }
                        items(uiState.checklistItems.take(6), key = { it.id }) { task ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleChecklist(task) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.isCompleted,
                                        onCheckedChange = { viewModel.toggleChecklist(task) }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        Text(
                                            text = task.category.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = onOpenChecklist,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Open Full Checklist")
                            }
                        }
                    }

                    PrepCategory.FOOD_STORAGE -> {
                        val grouped = uiState.foodItems.groupBy { it.storageLocation }
                        item {
                            Text("Active Storage Zones", style = MaterialTheme.typography.titleMedium)
                        }
                        if (grouped.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = visual.icon,
                                    title = "No storage zones populated",
                                    message = "Add emergency food items in Pantry to track stock per shelf and kit."
                                )
                            }
                        } else {
                            items(grouped.entries.toList(), key = { it.key.name }) { (loc, list) ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenInPantry(null) },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(loc.displayName, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${list.size} item${if (list.size == 1) "" else "s"} · ${ReadinessCalculator.formatNumber(list.sumOf { it.totalCalories })} kcal",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                                    }
                                }
                            }
                        }
                    }

                    PrepCategory.MEAL_PLANNING -> {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                shape = MaterialTheme.shapes.large
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Household Meal Target",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "${ReadinessCalculator.formatNumber(uiState.settings.dailyCalorieNeed)} kcal/day · ${uiState.settings.targetDays}-day goal (${ReadinessCalculator.formatNumber(uiState.settings.targetTotalCalories)} kcal total)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    uiState.summary?.let { s ->
                                        Text(
                                            text = "Current stock covers ~${ReadinessCalculator.formatOneDecimal(s.foodDaysCovered)} days of food.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = onOpenSettings,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Adjust Household & Target Days")
                            }
                        }
                    }

                    else -> {
                        item {
                            Text(
                                text = "Stocked Items (${matchingFoods.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (matchingFoods.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = visual.icon,
                                    title = "No items in ${category.shortTitle} yet",
                                    message = "Tap below to add emergency food items to this category."
                                )
                            }
                        } else {
                            items(matchingFoods, key = { it.id }) { item ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val matchId = viewModel.matchCatalogId(item)
                                            if (matchId != null) {
                                                onOpenFoodDetail(matchId)
                                            } else {
                                                onOpenInPantry(item)
                                            }
                                        },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        FoodCategoryIllustration(category = item.category, size = 48.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${ReadinessCalculator.formatQuantity(item.quantity)} ${item.unit} · ${ReadinessCalculator.formatNumber(item.totalCalories)} kcal",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            ExpiryStatusBadge(
                                                status = item.expiryStatus(warningWindowDays = uiState.settings.expiryWarningDays)
                                            )
                                        }
                                        IconButton(onClick = { viewModel.toggleFavorite(item) }) {
                                            Icon(
                                                imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = "Toggle favorite",
                                                tint = if (item.isFavorite) BerryWarm else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = { onOpenInPantry(null) },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Browse & Add in Pantry")
                            }
                        }
                    }
                }

                // Structured Offline Food Database entries for this category
                val catalogForCategory = uiState.catalogEntriesFor(category)
                if (catalogForCategory.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Offline Database Entries (${catalogForCategory.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(catalogForCategory, key = { it.id }) { entry ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenFoodDetail(entry.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FoodCategoryIllustration(category = entry.pantryCategory, size = 44.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = entry.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.toggleCatalogFavorite(entry.id) }
                                ) {
                                    val isFav = entry.id in uiState.favoriteCatalogIds
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = if (isFav) "Remove favorite" else "Save favorite",
                                        tint = if (isFav) BerryWarm else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenFoodSafety),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Food Safety & Prep Guides",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Hygiene, contamination, allergens & power outages",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                // Curated field guides for every category
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Recommended Guides & Essentials",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(guideEntries, key = { it.title }) { entry ->
                    GuideEntryCard(entry = entry)
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun GuideEntryCard(entry: CategoryGuideEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(text = entry.title, style = MaterialTheme.typography.titleSmall)
            }
            Text(
                text = entry.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = entry.meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = entry.tip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
