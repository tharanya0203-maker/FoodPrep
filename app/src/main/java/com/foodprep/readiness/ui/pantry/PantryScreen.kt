package com.foodprep.readiness.ui.pantry

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import com.foodprep.readiness.ui.components.ConfirmationDialog
import com.foodprep.readiness.ui.components.EmptyPantryIllustration
import com.foodprep.readiness.ui.components.EmptyStateCard
import com.foodprep.readiness.ui.components.ExpiryStatusBadge
import com.foodprep.readiness.ui.components.FoodCategoryIllustration
import com.foodprep.readiness.ui.components.ResponsiveContainer
import com.foodprep.readiness.ui.theme.BerryWarm
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun PantryScreen(
    viewModel: PantryViewModel,
    pendingFilterRequest: PantryFilterRequest? = null,
    onConsumeFilterRequest: () -> Unit = {},
    onOpenFoodDetail: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditor by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<FoodItem?>(null) }
    var itemToDelete by remember { mutableStateOf<FoodItem?>(null) }

    LaunchedEffect(pendingFilterRequest?.nonce) {
        if (pendingFilterRequest != null) {
            viewModel.applyFilterRequest(pendingFilterRequest)
            onConsumeFilterRequest()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingItem = null
                    showEditor = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add food item")
            }
        }
    ) { innerPadding ->
        ResponsiveContainer(modifier = Modifier.padding(innerPadding)) { layout ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = layout.horizontalPadding)
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Emergency Pantry",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "${uiState.items.size} items · ${ReadinessCalculator.formatNumber(uiState.totalCalories)} kcal shown",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = {
                            val next = when (uiState.sortOrder) {
                                PantrySortOrder.EXPIRY_SOONEST -> PantrySortOrder.NAME_ASC
                                PantrySortOrder.NAME_ASC -> PantrySortOrder.CALORIES_DESC
                                PantrySortOrder.CALORIES_DESC -> PantrySortOrder.EXPIRY_SOONEST
                            }
                            viewModel.onSortOrderChange(next)
                        }
                    ) {
                        Icon(
                            Icons.Rounded.SwapVert,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.padding(2.dp))
                        Text(uiState.sortOrder.label)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text("Search food, shelf, or lot code...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                val chipColors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PantryExpiryFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = uiState.expiryFilter == filter,
                            onClick = { viewModel.onExpiryFilterChange(filter) },
                            label = { Text(filter.label) },
                            colors = chipColors,
                            shape = RoundedCornerShape(50)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedCategory == null,
                        onClick = { viewModel.onCategorySelected(null) },
                        label = { Text("All Groups") },
                        colors = chipColors,
                        shape = RoundedCornerShape(50)
                    )
                    FoodCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat,
                            onClick = {
                                viewModel.onCategorySelected(if (uiState.selectedCategory == cat) null else cat)
                            },
                            label = { Text(cat.displayName) },
                            colors = chipColors,
                            shape = RoundedCornerShape(50)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.items.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Inventory2,
                        title = "No matching food items",
                        message = "Tap + to stock shelf-stable staples or clear your active filters.",
                        illustration = { EmptyPantryIllustration(modifier = Modifier.size(96.dp)) },
                        modifier = Modifier.padding(top = 24.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp)
                    ) {
                        items(uiState.items, key = { it.id }) { item ->
                            FoodItemCard(
                                item = item,
                                warningWindowDays = uiState.settings.expiryWarningDays,
                                onEdit = {
                                    editingItem = item
                                    showEditor = true
                                },
                                onViewDetails = {
                                    viewModel.matchCatalogId(item)?.let { onOpenFoodDetail(it) }
                                },
                                hasGuide = viewModel.matchCatalogId(item) != null,
                                onToggleFavorite = { viewModel.toggleFavorite(item) },
                                onIncrement = { viewModel.adjustQuantity(item.id, 1.0) },
                                onDecrement = { viewModel.adjustQuantity(item.id, -1.0) },
                                onDelete = { itemToDelete = item }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        AddEditFoodSheet(
            existingItem = editingItem,
            onSave = { item ->
                viewModel.saveItem(item)
                showEditor = false
            },
            onDismiss = { showEditor = false }
        )
    }

    itemToDelete?.let { pending ->
        ConfirmationDialog(
            title = "Delete food item?",
            message = "Remove \"${pending.name}\" from your emergency pantry inventory?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteItem(pending.id)
                itemToDelete = null
            },
            onDismiss = { itemToDelete = null }
        )
    }
}

@Composable
private fun FoodItemCard(
    item: FoodItem,
    warningWindowDays: Int,
    onEdit: () -> Unit,
    onViewDetails: () -> Unit,
    hasGuide: Boolean,
    onToggleFavorite: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onDelete: () -> Unit
) {
    val today = LocalDate.now()
    val status = item.expiryStatus(today, warningWindowDays)
    val daysLeft = item.daysUntilExpiry(today)
    val expirySummary = when {
        daysLeft < 0 -> "Expired ${-daysLeft}d ago · ${item.expiryDate.format(DateTimeFormatter.ISO_LOCAL_DATE)}"
        daysLeft == 0L -> "Expires today"
        daysLeft <= 60 -> "Expires in ${daysLeft}d · ${item.expiryDate.format(DateTimeFormatter.ISO_LOCAL_DATE)}"
        else -> "Exp ${item.expiryDate.format(DateTimeFormatter.ISO_LOCAL_DATE)} · ${daysLeft}d left"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                FoodCategoryIllustration(category = item.category, size = 54.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (hasGuide) {
                            IconButton(
                                onClick = onViewDetails,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = "Open food details and safety guide",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (item.isFavorite) "Remove favorite" else "Add favorite",
                                tint = if (item.isFavorite) BerryWarm else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.category.displayName} · ${item.storageLocation.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExpiryStatusBadge(status = status)
                        Text(
                            text = expirySummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (item.notes.isNotBlank()) {
                Text(
                    text = item.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${ReadinessCalculator.formatQuantity(item.quantity)} ${item.unit} · ${ReadinessCalculator.formatNumber(item.totalCalories)} kcal",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onDecrement, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onIncrement, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete item",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
