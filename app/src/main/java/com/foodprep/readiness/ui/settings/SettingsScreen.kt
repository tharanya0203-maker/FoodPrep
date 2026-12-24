package com.foodprep.readiness.ui.settings

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodprep.readiness.BuildConfig
import com.foodprep.readiness.domain.model.ThemeMode
import com.foodprep.readiness.domain.model.UnitSystem
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import com.foodprep.readiness.ui.components.ConfirmationDialog
import com.foodprep.readiness.ui.components.ResponsiveContainer
import kotlinx.coroutines.launch

private val TargetDayOptions = listOf(3, 7, 14, 30, 60, 90, 180)
private val WarningDayOptions = listOf(7, 14, 30, 60, 90)

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenAbout: () -> Unit = {},
    onOpenCategories: () -> Unit = {},
    onOpenFoodDatabase: () -> Unit = {},
    onOpenSearchFavorites: () -> Unit = {},
    onOpenSafetyHub: () -> Unit = {}
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showRestoreConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setExpiryReminders(context, granted)
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    ResponsiveContainer { layout ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = layout.horizontalPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Settings & Household",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Calorie, water, and rotation alerts adapt automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SettingsCard(title = "Household Members", icon = Icons.Rounded.FamilyRestroom) {
                    StepperRow(
                        label = "Adults",
                        subtitle = "${settings.caloriesPerAdultPerDay} kcal/day each",
                        value = settings.adults,
                        onDecrement = { viewModel.adjustAdults(-1) },
                        onIncrement = { viewModel.adjustAdults(1) }
                    )
                    StepperRow(
                        label = "Children",
                        subtitle = "${settings.caloriesPerChildPerDay} kcal/day each",
                        value = settings.children,
                        onDecrement = { viewModel.adjustChildren(-1) },
                        onIncrement = { viewModel.adjustChildren(1) }
                    )
                    StepperRow(
                        label = "Pets",
                        subtitle = "Adds extra drinking water buffer",
                        value = settings.pets,
                        onDecrement = { viewModel.adjustPets(-1) },
                        onIncrement = { viewModel.adjustPets(1) }
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Daily need: ${ReadinessCalculator.formatNumber(settings.dailyCalorieNeed)} kcal · " +
                            ReadinessCalculator.formatVolume(settings.dailyWaterLitersNeed, settings.unitSystem),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item {
                SettingsCard(title = "Readiness Horizon", icon = Icons.Rounded.Schedule) {
                    Text(
                        text = "Target days of emergency autonomy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TargetDayOptions.forEach { days ->
                            FilterChip(
                                selected = settings.targetDays == days,
                                onClick = { viewModel.setTargetDays(days) },
                                label = { Text("${days}d") },
                                colors = chipColors,
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Expiry warning window",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WarningDayOptions.forEach { days ->
                            FilterChip(
                                selected = settings.expiryWarningDays == days,
                                onClick = { viewModel.setWarningDays(days) },
                                label = { Text("${days}d") },
                                colors = chipColors,
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }
                }
            }

            item {
                SettingsCard(title = "Preferences & Alerts", icon = Icons.Rounded.Tune) {
                    Text(
                        text = "Units",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UnitSystem.entries.forEach { system ->
                            FilterChip(
                                selected = settings.unitSystem == system,
                                onClick = { viewModel.setUnitSystem(system) },
                                label = { Text(system.displayName) },
                                colors = chipColors,
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(mode.displayName) },
                                colors = chipColors,
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Expiry Reminders",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Background check via WorkManager (offline)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.expiryRemindersEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        viewModel.setExpiryReminders(context, true)
                                    } else {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    viewModel.setExpiryReminders(context, enable)
                                }
                            }
                        )
                    }
                }
            }

            item {
                SettingsCard(title = "Export & Data Management", icon = Icons.Rounded.Share) {
                    Button(
                        onClick = {
                            scope.launch {
                                val report = viewModel.generateExportReport()
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "FoodPrep Readiness Report")
                                    putExtra(Intent.EXTRA_TEXT, report)
                                }
                                try {
                                    context.startActivity(
                                        Intent.createChooser(sendIntent, "Share Readiness Report")
                                    )
                                } catch (_: ActivityNotFoundException) {
                                    // Device has no share handler available
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text("Export Readiness Report")
                    }

                    OutlinedButton(
                        onClick = { showRestoreConfirm = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text("Restore Starter Kit Data")
                    }

                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text("Clear Food & Water Inventory")
                    }
                }
            }

            item {
                SettingsCard(title = "Explore & Quick Links", icon = Icons.Rounded.Category) {
                    SettingsLinkRow(
                        icon = Icons.Rounded.Category,
                        title = "8 Food Categories",
                        subtitle = "Browse Ready-to-Eat, Canned, Water, Storage & more",
                        onClick = onOpenCategories
                    )
                    SettingsLinkRow(
                        icon = Icons.Rounded.MenuBook,
                        title = "Offline Food Database (32 Items)",
                        subtitle = "Storage, prep steps, allergens & dietary profiles",
                        onClick = onOpenFoodDatabase
                    )
                    SettingsLinkRow(
                        icon = Icons.Rounded.Favorite,
                        title = "Instant Search & Favorites",
                        subtitle = "Keyword search & Room-saved favorite foods",
                        onClick = onOpenSearchFavorites
                    )
                    SettingsLinkRow(
                        icon = Icons.Rounded.Security,
                        title = "Food Safety & Prep Hub",
                        subtitle = "Hygiene, contamination, allergens & power outages",
                        onClick = onOpenSafetyHub
                    )
                }
            }

            item {
                SettingsCard(title = "About, Privacy & Disclaimers", icon = Icons.Rounded.Info) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "100% offline · zero INTERNET permission · no accounts or ads",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenAbout,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text("View About, Privacy & Safety Disclaimer")
                    }
                }
            }

            item {
                Text(
                    text = "FoodPrep v${BuildConfig.VERSION_NAME} · 100% offline SQLite & DataStore",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 18.dp)
                )
            }
        }
    }

    if (showRestoreConfirm) {
        ConfirmationDialog(
            title = "Restore starter kit?",
            message = "This replaces your current pantry, water reserves, and checklist with the realistic starter dataset.",
            confirmLabel = "Restore",
            isDestructive = false,
            onConfirm = {
                viewModel.restoreStarterData()
                showRestoreConfirm = false
            },
            onDismiss = { showRestoreConfirm = false }
        )
    }

    if (showClearConfirm) {
        ConfirmationDialog(
            title = "Clear all inventory?",
            message = "Permanently remove all food and water entries from this device. Checklist tasks will be kept.",
            confirmLabel = "Clear All",
            onConfirm = {
                viewModel.clearAllInventory()
                showClearConfirm = false
            },
            onDismiss = { showClearConfirm = false }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            content()
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    subtitle: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDecrement, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", modifier = Modifier.size(18.dp))
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(onClick = onIncrement, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun SettingsLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
