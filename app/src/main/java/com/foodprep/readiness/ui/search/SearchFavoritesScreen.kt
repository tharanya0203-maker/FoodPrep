package com.foodprep.readiness.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodprep.readiness.domain.model.EmergencyFoodEntry
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import com.foodprep.readiness.ui.components.EmptyStateCard
import com.foodprep.readiness.ui.components.FoodCategoryIllustration
import com.foodprep.readiness.ui.components.ResponsiveContainer
import com.foodprep.readiness.ui.theme.BerryWarm

private val QuickKeywords = listOf(
    "No-Cook",
    "Protein",
    "Gluten-Free",
    "Vegan",
    "Rice",
    "Beans",
    "Infant",
    "Can Opener"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchFavoritesScreen(
    viewModel: SearchFavoritesViewModel,
    initialTab: SearchFavoritesTab = SearchFavoritesTab.SEARCH,
    onBack: () -> Unit,
    onOpenFoodDetail: (String) -> Unit,
    onOpenPantryItem: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialTab) {
        viewModel.selectTab(initialTab)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.selectedTab == SearchFavoritesTab.SEARCH) "Search Foods"
                        else "Saved Favorites"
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = layout.horizontalPadding)
            ) {
                // Mode switcher pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val chipColors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    FilterChip(
                        selected = uiState.selectedTab == SearchFavoritesTab.SEARCH,
                        onClick = { viewModel.selectTab(SearchFavoritesTab.SEARCH) },
                        label = { Text("Instant Search") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        colors = chipColors,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = uiState.selectedTab == SearchFavoritesTab.FAVORITES,
                        onClick = { viewModel.selectTab(SearchFavoritesTab.FAVORITES) },
                        label = { Text("Favorites (${uiState.totalFavoritesCount})") },
                        leadingIcon = { Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        colors = chipColors,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (uiState.selectedTab == SearchFavoritesTab.SEARCH) {
                    OutlinedTextField(
                        value = uiState.query,
                        onValueChange = viewModel::onQueryChange,
                        placeholder = { Text("Search food name, category, allergen, or keyword...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.query.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onQueryChange("") }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickKeywords.forEach { keyword ->
                            val selected = uiState.query.equals(keyword, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    viewModel.onQueryChange(if (selected) "" else keyword)
                                },
                                label = { Text(keyword) },
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (uiState.catalogResults.isEmpty() && uiState.pantryResults.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Search,
                            title = "No matches found",
                            message = "Try searching another food name, category, allergen, or dietary keyword.",
                            modifier = Modifier.padding(top = 20.dp)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
                        ) {
                            if (uiState.pantryResults.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "In Your Pantry (${uiState.pantryResults.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                items(uiState.pantryResults, key = { "pantry_${it.id}" }) { item ->
                                    FavoritePantryRowCard(
                                        item = item,
                                        onToggleFavorite = { viewModel.togglePantryFavorite(item) },
                                        onClick = {
                                            val matchId = viewModel.matchCatalogId(item)
                                            if (matchId != null) onOpenFoodDetail(matchId)
                                            else onOpenPantryItem(item.name)
                                        }
                                    )
                                }
                            }

                            if (uiState.catalogResults.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Offline Food Database (${uiState.catalogResults.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                items(uiState.catalogResults, key = { it.id }) { entry ->
                                    SearchCatalogRowCard(
                                        entry = entry,
                                        isFavorite = entry.id in uiState.favoriteCatalogIds,
                                        onToggleFavorite = { viewModel.toggleCatalogFavorite(entry.id) },
                                        onClick = { onOpenFoodDetail(entry.id) }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    if (uiState.totalFavoritesCount == 0) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            EmptyStateCard(
                                icon = Icons.Rounded.FavoriteBorder,
                                title = "No favorites saved yet",
                                message = "Tap the heart on any emergency food entry to keep it saved offline in Room."
                            )
                            Button(
                                onClick = { viewModel.selectTab(SearchFavoritesTab.SEARCH) },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Browse Emergency Foods")
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
                        ) {
                            if (uiState.favoriteCatalogEntries.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Saved Guides & Staples (${uiState.favoriteCatalogEntries.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                items(uiState.favoriteCatalogEntries, key = { "fav_cat_${it.id}" }) { entry ->
                                    SearchCatalogRowCard(
                                        entry = entry,
                                        isFavorite = true,
                                        onToggleFavorite = { viewModel.toggleCatalogFavorite(entry.id) },
                                        onClick = { onOpenFoodDetail(entry.id) }
                                    )
                                }
                            }

                            if (uiState.favoritePantryItems.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Favorited Pantry Stock (${uiState.favoritePantryItems.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                items(uiState.favoritePantryItems, key = { "fav_pantry_${it.id}" }) { item ->
                                    FavoritePantryRowCard(
                                        item = item,
                                        onToggleFavorite = { viewModel.togglePantryFavorite(item) },
                                        onClick = {
                                            val matchId = viewModel.matchCatalogId(item)
                                            if (matchId != null) onOpenFoodDetail(matchId)
                                            else onOpenPantryItem(item.name)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchCatalogRowCard(
    entry: EmergencyFoodEntry,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FoodCategoryIllustration(category = entry.pantryCategory, size = 48.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.prepCategory.shortTitle} · ${entry.dietaryTags}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (entry.noCookReady) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "NO-COOK",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove favorite" else "Save favorite",
                    tint = if (isFavorite) BerryWarm else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FavoritePantryRowCard(
    item: FoodItem,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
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
                    text = "${ReadinessCalculator.formatQuantity(item.quantity)} ${item.unit} · ${item.storageLocation.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (item.isFavorite) "Remove favorite" else "Save favorite",
                    tint = if (item.isFavorite) BerryWarm else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
