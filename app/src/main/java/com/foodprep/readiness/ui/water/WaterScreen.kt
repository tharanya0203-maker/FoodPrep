package com.foodprep.readiness.ui.water

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sanitizer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodprep.readiness.domain.model.UnitSystem
import com.foodprep.readiness.domain.model.WaterEntry
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import com.foodprep.readiness.ui.components.ConfirmationDialog
import com.foodprep.readiness.ui.components.EmptyStateCard
import com.foodprep.readiness.ui.components.StatusBadge
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun WaterScreen(viewModel: WaterViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditor by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<WaterEntry?>(null) }
    var entryToDelete by remember { mutableStateOf<WaterEntry?>(null) }

    val progress = (uiState.totalLiters / uiState.targetLiters.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEntry = null
                    showEditor = true
                }
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add water reserve")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Water Reserves",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "FEMA baseline: ~3.8 L (1 gal) per person per day for drinking & sanitation",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = ReadinessCalculator.formatVolume(uiState.totalLiters, uiState.settings.unitSystem),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Goal: ${ReadinessCalculator.formatVolume(uiState.targetLiters, uiState.settings.unitSystem)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${ReadinessCalculator.formatOneDecimal(uiState.daysCovered)} days",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "${(progress * 100).toInt()}% of target",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(MaterialTheme.shapes.small)
                        )
                    }
                }
            }

            if (uiState.entries.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.WaterDrop,
                        title = "No water reserves logged",
                        message = "Tap + to track bottled water cases, jugs, drums, or water heater reserves."
                    )
                }
            } else {
                items(uiState.entries, key = { it.id }) { entry ->
                    WaterEntryCard(
                        entry = entry,
                        unitSystem = uiState.settings.unitSystem,
                        onEdit = {
                            editingEntry = entry
                            showEditor = true
                        },
                        onIncrement = { viewModel.adjustContainers(entry.id, 1) },
                        onDecrement = { viewModel.adjustContainers(entry.id, -1) },
                        onMarkRotated = { viewModel.markRotatedToday(entry) },
                        onDelete = { entryToDelete = entry }
                    )
                }
            }

            item {
                DisinfectionReferenceCard()
            }

            item { Spacer(modifier = Modifier.height(76.dp)) }
        }
    }

    if (showEditor) {
        AddEditWaterSheet(
            existingEntry = editingEntry,
            onSave = { entry ->
                viewModel.saveEntry(entry)
                showEditor = false
            },
            onDismiss = { showEditor = false }
        )
    }

    entryToDelete?.let { pending ->
        ConfirmationDialog(
            title = "Delete water reserve?",
            message = "Remove \"${pending.label}\" from your water tracking?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteEntry(pending.id)
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }
}

@Composable
private fun WaterEntryCard(
    entry: WaterEntry,
    unitSystem: UnitSystem,
    onEdit: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onMarkRotated: () -> Unit,
    onDelete: () -> Unit
) {
    val today = LocalDate.now()
    val daysLeft = entry.daysUntilRotation(today)
    val overdue = daysLeft < 0L
    val soon = daysLeft in 0L..30L

    val badgeColors = when {
        overdue -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        soon -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
    val badgeLabel = when {
        overdue -> "ROTATE OVERDUE"
        soon -> "ROTATE SOON"
        entry.treated -> "POTABLE"
        else -> "UNTREATED"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.medium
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = entry.label, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${entry.sourceType.displayName} · ${entry.storageLocation.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(
                    text = badgeLabel,
                    backgroundColor = badgeColors.first,
                    contentColor = badgeColors.second
                )
            }

            Text(
                text = "Next rotation: ${entry.nextRotationDate.format(DateTimeFormatter.ISO_LOCAL_DATE)} " +
                    if (overdue) "(${-daysLeft}d overdue)" else "(${daysLeft}d left)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${entry.containerCount} × ${ReadinessCalculator.formatVolume(entry.litersPerContainer, unitSystem)} = ${ReadinessCalculator.formatVolume(entry.totalLiters, unitSystem)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrement, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Remove container")
                    }
                    IconButton(onClick = onIncrement, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add container")
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete water entry",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (overdue || soon) {
                TextButton(onClick = onMarkRotated) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.padding(2.dp))
                    Text("Mark rotated today")
                }
            }
        }
    }
}

@Composable
private fun DisinfectionReferenceCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Sanitizer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Emergency Water Disinfection Guide",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Text(
                text = "• Boiling (safest): Bring clear water to a rolling boil for 1 full minute (3 minutes above 2,000 m / 6,500 ft). Cool before storing.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "• Unscented Bleach (6%–8.25%): Filter cloudy water through cloth first. Add 8 drops per gallon (2 drops per liter), stir, and wait 30 minutes. Water should have a slight chlorine odor.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "• Double dose for cloudy or very cold water. Never use scented, splash-less, or color-safe bleach.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
