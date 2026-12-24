package com.foodprep.readiness.domain.usecase

import com.foodprep.readiness.domain.model.CategoryBreakdown
import com.foodprep.readiness.domain.model.ExpiryStatus
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.ReadinessSummary
import com.foodprep.readiness.domain.model.UnitSystem
import com.foodprep.readiness.domain.model.WaterEntry
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

class ReadinessCalculator {

    fun calculate(
        foodItems: List<FoodItem>,
        waterEntries: List<WaterEntry>,
        checklistItems: List<ReadinessChecklistItem>,
        settings: HouseholdSettings,
        today: LocalDate = LocalDate.now()
    ): ReadinessSummary {
        var totalCalories = 0L
        var usableCalories = 0L
        var expiredCount = 0
        var urgentCount = 0
        var rotateSoonCount = 0

        for (item in foodItems) {
            val calories = item.totalCalories
            totalCalories += calories
            when (item.expiryStatus(today, settings.expiryWarningDays)) {
                ExpiryStatus.EXPIRED -> expiredCount++
                ExpiryStatus.URGENT -> {
                    urgentCount++
                    usableCalories += calories
                }
                ExpiryStatus.ROTATE_SOON -> {
                    rotateSoonCount++
                    usableCalories += calories
                }
                ExpiryStatus.FRESH -> usableCalories += calories
            }
        }

        val targetCalories = settings.targetTotalCalories
        val foodRatio = (usableCalories.toDouble() / targetCalories.toDouble()).coerceIn(0.0, 1.0)
        val foodScore = (foodRatio * 100.0).roundToInt()
        val foodDaysCovered = usableCalories.toDouble() / settings.dailyCalorieNeed.toDouble()

        val totalWaterLiters = waterEntries.sumOf { it.totalLiters }
        val targetWaterLiters = settings.targetTotalWaterLiters
        val waterRatio = (totalWaterLiters / targetWaterLiters).coerceIn(0.0, 1.0)
        val waterScore = (waterRatio * 100.0).roundToInt()
        val waterDaysCovered = totalWaterLiters / settings.dailyWaterLitersNeed
        val overdueWaterCount = waterEntries.count { it.isRotationOverdue(today) }

        val totalChecklist = checklistItems.size
        val completedChecklist = checklistItems.count { it.isCompleted }
        val checklistRatio = if (totalChecklist == 0) 0.0 else completedChecklist.toDouble() / totalChecklist
        val checklistScore = (checklistRatio * 100.0).roundToInt()

        val freshnessScore = when {
            foodItems.isEmpty() -> 0
            else -> {
                val penalty = (expiredCount * 20) + (urgentCount * 7) + (overdueWaterCount * 10)
                (100 - penalty).coerceIn(0, 100)
            }
        }

        val overallScore = (
            foodScore * 0.40 +
                waterScore * 0.30 +
                checklistScore * 0.20 +
                freshnessScore * 0.10
            ).roundToInt().coerceIn(0, 100)

        val estimatedSurvivalDays = min(foodDaysCovered, waterDaysCovered)
        val limitingFactor = when {
            foodItems.isEmpty() && waterEntries.isEmpty() -> "No food or water logged"
            waterDaysCovered < foodDaysCovered -> "Water supply"
            foodDaysCovered < waterDaysCovered -> "Food calories"
            else -> "Balanced"
        }

        val breakdown = foodItems
            .groupBy { it.category }
            .map { (category, items) ->
                CategoryBreakdown(
                    category = category,
                    itemCount = items.size,
                    totalCalories = items.sumOf { it.totalCalories }
                )
            }
            .sortedByDescending { it.totalCalories }

        return ReadinessSummary(
            overallScore = overallScore,
            foodScore = foodScore,
            waterScore = waterScore,
            checklistScore = checklistScore,
            freshnessScore = freshnessScore,
            totalCaloriesAvailable = totalCalories,
            targetCalories = targetCalories,
            usableCalories = usableCalories,
            foodDaysCovered = foodDaysCovered,
            totalWaterLiters = totalWaterLiters,
            targetWaterLiters = targetWaterLiters,
            waterDaysCovered = waterDaysCovered,
            estimatedSurvivalDays = estimatedSurvivalDays,
            limitingFactor = limitingFactor,
            totalFoodItems = foodItems.size,
            expiredCount = expiredCount,
            urgentExpiringCount = urgentCount,
            rotateSoonCount = rotateSoonCount,
            overdueWaterCount = overdueWaterCount,
            completedChecklistCount = completedChecklist,
            totalChecklistCount = totalChecklist,
            categoryBreakdown = breakdown
        )
    }

    fun buildExportReport(
        summary: ReadinessSummary,
        foodItems: List<FoodItem>,
        waterEntries: List<WaterEntry>,
        checklistItems: List<ReadinessChecklistItem>,
        settings: HouseholdSettings,
        today: LocalDate = LocalDate.now()
    ): String {
        val dateFmt = DateTimeFormatter.ISO_LOCAL_DATE
        val sb = StringBuilder()
        sb.appendLine("FOODPREP — EMERGENCY READINESS REPORT")
        sb.appendLine("Generated: ${today.format(dateFmt)}")
        sb.appendLine("Household: ${settings.adults} adults, ${settings.children} children, ${settings.pets} pets")
        sb.appendLine("Target Horizon: ${settings.targetDays} days")
        sb.appendLine()
        sb.appendLine("=== READINESS SUMMARY ===")
        sb.appendLine("Overall Score: ${summary.overallScore}% (${summary.readinessTier})")
        sb.appendLine("Food Coverage: ${summary.foodScore}% (${formatNumber(summary.usableCalories)} / ${formatNumber(summary.targetCalories)} kcal | ~${formatOneDecimal(summary.foodDaysCovered)} days)")
        sb.appendLine("Water Coverage: ${summary.waterScore}% (${formatVolume(summary.totalWaterLiters, settings.unitSystem)} / ${formatVolume(summary.targetWaterLiters, settings.unitSystem)} | ~${formatOneDecimal(summary.waterDaysCovered)} days)")
        sb.appendLine("Checklist: ${summary.completedChecklistCount}/${summary.totalChecklistCount} (${summary.checklistScore}%)")
        sb.appendLine("Limiting Factor: ${summary.limitingFactor}")
        sb.appendLine()

        val flagged = foodItems
            .filter { it.expiryStatus(today, settings.expiryWarningDays) in listOf(ExpiryStatus.EXPIRED, ExpiryStatus.URGENT) }
            .sortedBy { it.expiryDateEpochDay }
        if (flagged.isNotEmpty()) {
            sb.appendLine("=== PRIORITY ROTATION / EXPIRING ITEMS ===")
            for (item in flagged) {
                val days = item.daysUntilExpiry(today)
                val statusText = if (days < 0) "EXPIRED (${-days}d ago)" else "Expires in ${days}d"
                sb.appendLine("- ${item.name} (${formatQuantity(item.quantity)} ${item.unit}) [$statusText] — ${item.storageLocation.displayName}")
            }
            sb.appendLine()
        }

        sb.appendLine("=== PANTRY INVENTORY (${foodItems.size} items) ===")
        for (item in foodItems.sortedBy { it.expiryDateEpochDay }) {
            sb.appendLine("- ${item.name} | ${item.category.displayName} | ${formatQuantity(item.quantity)} ${item.unit} | ${formatNumber(item.totalCalories)} kcal | Exp: ${item.expiryDate.format(dateFmt)}")
        }
        sb.appendLine()

        sb.appendLine("=== WATER RESERVES (${waterEntries.size} entries) ===")
        for (entry in waterEntries) {
            val vol = formatVolume(entry.totalLiters, settings.unitSystem)
            sb.appendLine("- ${entry.label} (${entry.sourceType.displayName}) | $vol | Next rotation: ${entry.nextRotationDate.format(dateFmt)}")
        }
        sb.appendLine()

        val incomplete = checklistItems.filter { !it.isCompleted }
        if (incomplete.isNotEmpty()) {
            sb.appendLine("=== OPEN READINESS TASKS (${incomplete.size}) ===")
            for (task in incomplete) {
                sb.appendLine("[ ] ${task.title} (${task.category.displayName})")
            }
        }
        return sb.toString()
    }

    companion object {
        const val LITERS_PER_GALLON = 3.78541

        fun formatVolume(liters: Double, unitSystem: UnitSystem): String {
            return if (unitSystem == UnitSystem.IMPERIAL) {
                String.format(Locale.US, "%.1f gal", liters / LITERS_PER_GALLON)
            } else {
                String.format(Locale.US, "%.1f L", liters)
            }
        }

        fun formatOneDecimal(value: Double): String =
            String.format(Locale.US, "%.1f", value)

        fun formatQuantity(value: Double): String =
            if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.US, "%.1f", value)

        fun formatNumber(value: Long): String =
            String.format(Locale.US, "%,d", value)
    }
}
