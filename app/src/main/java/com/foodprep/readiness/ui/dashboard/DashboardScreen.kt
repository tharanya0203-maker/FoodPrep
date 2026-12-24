package com.foodprep.readiness.ui.dashboard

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodprep.readiness.domain.model.ReadinessSummary
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import com.foodprep.readiness.ui.components.FoodCategoryIllustration
import com.foodprep.readiness.ui.components.FoodPrepHeroIllustration
import com.foodprep.readiness.ui.components.MetricCard
import com.foodprep.readiness.ui.components.ReadinessGauge
import com.foodprep.readiness.ui.components.ResponsiveContainer
import com.foodprep.readiness.ui.theme.ForestGreen
import com.foodprep.readiness.ui.theme.ForestGreenDeep
import com.foodprep.readiness.ui.theme.FreshGreen
import com.foodprep.readiness.ui.theme.FreshMintSoft
import com.foodprep.readiness.ui.theme.PureWhite
import com.foodprep.readiness.ui.theme.WaterBlueLight

private val ReadinessTips = listOf(
    "Rotate stock using FIFO (First-In, First-Out) so older items stay at the front of your shelves.",
    "Keep at least 3 days of zero-cook meals (nut butter, canned protein, oats, bars) ready for blackouts.",
    "An unopened fridge stays cold ~4 hours; a full freezer holds safe temperatures ~48 hours.",
    "Store drinking water off bare concrete away from sunlight, and rotate tap-filled jugs every 6 months."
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
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val summary = uiState.summary!!
    val settings = uiState.settings

    ResponsiveContainer { layout ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = layout.horizontalPadding,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ForestHeroBanner(
                    people = settings.totalPeople,
                    pets = settings.pets,
                    targetDays = settings.targetDays,
                    tier = summary.readinessTier,
                    isCompact = layout.isCompact
                )
            }

            item {
                HeroReadinessCard(
                    summary = summary,
                    targetDays = settings.targetDays,
                    isCompact = layout.isCompact
                )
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
                if (layout.isExpanded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricCard(
                            title = "CALORIES",
                            value = ReadinessCalculator.formatNumber(summary.usableCalories),
                            subtitle = "Goal: ${ReadinessCalculator.formatNumber(summary.targetCalories)}",
                            icon = Icons.Rounded.LocalFireDepartment,
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f).clickable { onNavigateToPantry(false) }
                        )
                        MetricCard(
                            title = "WATER",
                            value = ReadinessCalculator.formatVolume(summary.totalWaterLiters, settings.unitSystem),
                            subtitle = "Goal: ${ReadinessCalculator.formatVolume(summary.targetWaterLiters, settings.unitSystem)}",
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
                            modifier = Modifier.weight(1f).clickable { onNavigateToPantry(false) }
                        )
                        MetricCard(
                            title = "READY",
                            value = "${summary.completedChecklistCount}/${summary.totalChecklistCount}",
                            subtitle = "${summary.checklistScore}% done",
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
                                modifier = Modifier.weight(1f).clickable { onNavigateToPantry(false) }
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
                                modifier = Modifier.weight(1f).clickable { onNavigateToPantry(false) }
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

            if (summary.categoryBreakdown.isNotEmpty()) {
                item {
                    CategoryBreakdownCard(summary = summary)
                }
            }

            item {
                val tipIndex = (summary.totalFoodItems + summary.completedChecklistCount) % ReadinessTips.size
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Preparedness Tip",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = ReadinessTips[tipIndex],
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun ForestHeroBanner(
    people: Int,
    pets: Int,
    targetDays: Int,
    tier: String,
    isCompact: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(
                Brush.linearGradient(
                    colors = listOf(ForestGreenDeep, ForestGreen, FreshGreen)
                )
            )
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
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PureWhite.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = FreshMintSoft,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = tier.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = FreshMintSoft
                    )
                }
                Text(
                    text = "FoodPrep",
                    style = if (isCompact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall,
                    color = PureWhite
                )
                Text(
                    text = "$people ${if (people == 1) "person" else "people"}" +
                        (if (pets > 0) " · $pets pet${if (pets == 1) "" else "s"}" else "") +
                        " · $targetDays-day reserve goal",
                    style = MaterialTheme.typography.bodySmall,
                    color = FreshMintSoft.copy(alpha = 0.92f)
                )
            }
            FoodPrepHeroIllustration(
                modifier = Modifier.size(width = if (isCompact) 104.dp else 132.dp, height = if (isCompact) 92.dp else 112.dp)
            )
        }
    }
}

@Composable
private fun HeroReadinessCard(
    summary: ReadinessSummary,
    targetDays: Int,
    isCompact: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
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
                        size = 140.dp,
                        strokeWidth = 13.dp
                    )
                    ReadinessBreakdownColumn(summary = summary, modifier = Modifier.weight(1f))
                }
            }
            Text(
                text = "Calculated offline against your $targetDays-day emergency horizon.",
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
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column {
            Text(
                text = "ESTIMATED AUTONOMY",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "${ReadinessCalculator.formatOneDecimal(summary.estimatedSurvivalDays)} days",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Limiting factor: ${summary.limitingFactor}",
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
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50))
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
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = contentColor
                )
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Calories by Food Group",
                style = MaterialTheme.typography.titleMedium
            )
            summary.categoryBreakdown.take(5).forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FoodCategoryIllustration(category = entry.category, size = 42.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${entry.category.displayName} (${entry.itemCount})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${ReadinessCalculator.formatNumber(entry.totalCalories)} kcal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (entry.totalCalories.toFloat() / maxCalories.toFloat()).coerceIn(0f, 1f) },
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }
    }
}
