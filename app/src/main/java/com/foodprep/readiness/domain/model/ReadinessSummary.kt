package com.foodprep.readiness.domain.model

data class CategoryBreakdown(
    val category: FoodCategory,
    val itemCount: Int,
    val totalCalories: Long
)

data class ReadinessSummary(
    val overallScore: Int,
    val foodScore: Int,
    val waterScore: Int,
    val checklistScore: Int,
    val freshnessScore: Int,
    val totalCaloriesAvailable: Long,
    val targetCalories: Long,
    val usableCalories: Long,
    val foodDaysCovered: Double,
    val totalWaterLiters: Double,
    val targetWaterLiters: Double,
    val waterDaysCovered: Double,
    val estimatedSurvivalDays: Double,
    val limitingFactor: String,
    val totalFoodItems: Int,
    val expiredCount: Int,
    val urgentExpiringCount: Int,
    val rotateSoonCount: Int,
    val overdueWaterCount: Int,
    val completedChecklistCount: Int,
    val totalChecklistCount: Int,
    val categoryBreakdown: List<CategoryBreakdown>
) {
    val readinessTier: String
        get() = when {
            overallScore >= 85 -> "Resilient"
            overallScore >= 65 -> "Prepared"
            overallScore >= 40 -> "Building"
            else -> "Vulnerable"
        }
}
