package com.foodprep.readiness.domain.model

enum class UnitSystem(val displayName: String) {
    METRIC("Metric (L)"),
    IMPERIAL("Imperial (gal)");

    companion object {
        fun fromName(raw: String): UnitSystem =
            entries.firstOrNull { it.name == raw } ?: METRIC
    }
}

enum class ThemeMode(val displayName: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromName(raw: String): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

data class HouseholdSettings(
    val adults: Int = 2,
    val children: Int = 1,
    val pets: Int = 0,
    val targetDays: Int = 14,
    val caloriesPerAdultPerDay: Int = 2000,
    val caloriesPerChildPerDay: Int = 1400,
    val waterLitersPerPersonPerDay: Double = 3.8, // ~1 US gal (FEMA baseline)
    val petWaterLitersPerDay: Double = 1.0,
    val expiryWarningDays: Int = 30,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val expiryRemindersEnabled: Boolean = true
) {
    val totalPeople: Int
        get() = (adults + children).coerceAtLeast(1)

    val dailyCalorieNeed: Long
        get() = (adults.coerceAtLeast(0).toLong() * caloriesPerAdultPerDay +
            children.coerceAtLeast(0).toLong() * caloriesPerChildPerDay).coerceAtLeast(1200L)

    val targetTotalCalories: Long
        get() = dailyCalorieNeed * targetDays.coerceAtLeast(1)

    val dailyWaterLitersNeed: Double
        get() = (totalPeople * waterLitersPerPersonPerDay + pets.coerceAtLeast(0) * petWaterLitersPerDay)
            .coerceAtLeast(1.0)

    val targetTotalWaterLiters: Double
        get() = dailyWaterLitersNeed * targetDays.coerceAtLeast(1)
}
