package com.foodprep.readiness.ui.dashboard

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodprep.readiness.domain.model.ReadinessSummary
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import com.foodprep.readiness.ui.components.MetricCard
import com.foodprep.readiness.ui.components.ReadinessGauge
import com.foodprep.readiness.ui.theme.WaterBlueLight

private val ReadinessTips = listOf(
    "Rotate stock using FIFO (First-In, First-Out) so older items move to the front of shelves.",
    "Keep at least 3 days of zero-cook meals (nut butter, canned protein, oats, energy bars) for outages.",
    "An unopened refrigerator keeps food cold ~4 hours; a full freezer holds ~48 hours.",
    "Store drinking water away from concrete floors and sunlight, and rotate tap-filled jugs every 6 months."
)

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToPantry: (filterExpiring: Boolean) -> Unit,
    onNavigateToWater: () -> Unit,
    onNavigateToChecklist: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading || uiState.summary == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val summary = uiState.summary!!
    val settings = uiState.settings

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "FoodPrep",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${settings.totalPeople} ${if (settings.totalPeople == 1) "person" else "people"}" +
                            (if (settings.pets > 0) " · ${settings.pets} pet${if (settings.pets == 1) "" else "s"}" else "") +
                            " · ${settings.targetDays}-day goal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        item {
            HeroReadinessCard(summary = summary, targetDays = settings.targetDays)
        }

        if (summary.expiredCount > 0 || summary.urgentExpiringCount > 0 || summary.overdueWaterCount > 0) {
            item {
                AttentionAlertBanner(
                    summary = summary,
                    onClick = { onNavigateToPantry(true) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "USABLE CALORIES",
                    value = ReadinessCalculator.formatNumber(summary.usableCalories),
                    subtitle = "Goal: ${ReadinessCalculator.formatNumber(summary.targetCalories)}",
                    icon = Icons.Rounded.LocalFireDepartment,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToPantry(false) }
                )
                MetricCard(
                    title = "WATER RESERVE",
                    value = ReadinessCalculator.formatVolume(summary.totalWaterLiters, settings.unitSystem),
                    subtitle = "Goal: ${ReadinessCalculator.formatVolume(summary.targetWaterLiters, settings.unitSystem)}",
                    icon = Icons.Rounded.WaterDrop,
                    accentColor = WaterBlueLight,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToWater() }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "PANTRY STOCK",
                    value = "${summary.totalFoodItems} items",
                    subtitle = "${ReadinessCalculator.formatOneDecimal(summary.foodDaysCovered)} days food",
                    icon = Icons.Rounded.Inventory2,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToPantry(false) }
                )
                MetricCard(
                    title = "CHECKLIST",
                    value = "${summary.completedChecklistCount}/${summary.totalChecklistCount}",
                    subtitle = "${summary.checklistScore}% ready",
                    icon = Icons.Rounded.Checklist,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToChecklist() }
                )
            }
        }

        if (summary.categoryBreakdown.isNotEmpty()) {
            item {
                CategoryBreakdownCard(summary = summary)
            }
        }

        item {
            val tipIndex = (summary.totalFoodItems + summary.completedChecklistCount) % ReadinessTips.size
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Column {
                        Text(
                            text = "Preparedness Tip",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = ReadinessTips[tipIndex],
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroReadinessCard(
    summary: ReadinessSummary,
    targetDays: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ReadinessGauge(
                    score = summary.overallScore,
                    tierLabel = summary.readinessTier,
                    size = 136.dp,
                    strokeWidth = 12.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column {
                        Text(
                            text = "Estimated Autonomy",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${ReadinessCalculator.formatOneDecimal(summary.estimatedSurvivalDays)} days",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Limit: ${summary.limitingFactor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    ScoreBarRow(label = "Food (40%)", score = summary.foodScore)
                    ScoreBarRow(label = "Water (30%)", score = summary.waterScore)
                    ScoreBarRow(label = "Plan (20%)", score = summary.checklistScore)
                    ScoreBarRow(label = "Freshness (10%)", score = summary.freshnessScore)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Based on a $targetDays-day emergency horizon calculated offline on device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScoreBarRow(label: String, score: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$score%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(MaterialTheme.shapes.small)
        )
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
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = contentColor
            )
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
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Review items",
                tint = contentColor
            )
        }
    }
}

@Composable
private fun CategoryBreakdownCard(summary: ReadinessSummary) {
    val maxCalories = summary.categoryBreakdown.maxOfOrNull { it.totalCalories }?.coerceAtLeast(1L) ?: 1L
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Calories by Food Group",
                style = MaterialTheme.typography.titleMedium
            )
            summary.categoryBreakdown.take(5).forEach { entry ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${entry.category.displayName} (${entry.itemCount})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${ReadinessCalculator.formatNumber(entry.totalCalories)} kcal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (entry.totalCalories.toFloat() / maxCalories.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(MaterialTheme.shapes.small)
                    )
                }
            }
        }
    }
}
