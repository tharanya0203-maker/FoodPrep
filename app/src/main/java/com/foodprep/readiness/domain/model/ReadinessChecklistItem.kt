package com.foodprep.readiness.domain.model

enum class ChecklistCategory(val displayName: String, val planningTip: String) {
    DRINKING_WATER(
        displayName = "Drinking Water",
        planningTip = "Plan at least 3.8 L (1 gal) per person per day for drinking and basic sanitation."
    ),
    FOOD_SUPPLIES(
        displayName = "Food Supplies",
        planningTip = "Prioritize familiar, high-calorie shelf-stable and no-cook staples your household eats."
    ),
    STORAGE(
        displayName = "Storage",
        planningTip = "Keep stock cool, dark, dry (10°C–21°C / 50°F–70°F), off bare floors, and rotated FIFO."
    ),
    COOKING_EQUIPMENT(
        displayName = "Cooking Equipment",
        planningTip = "Store non-electric tools and operate fuel camp stoves strictly outdoors for CO safety."
    ),
    DIETARY_NEEDS(
        displayName = "Dietary Needs",
        planningTip = "Protect infant, medical, diabetic, low-sodium, and allergy-safe foods in separate bins."
    );

    companion object {
        fun fromName(raw: String): ChecklistCategory = when (raw) {
            DRINKING_WATER.name, "SANITATION" -> DRINKING_WATER
            FOOD_SUPPLIES.name, "GO_BAG" -> FOOD_SUPPLIES
            STORAGE.name, "ROTATION" -> STORAGE
            COOKING_EQUIPMENT.name, "COOKING_POWER", "GEAR_TOOLS" -> COOKING_EQUIPMENT
            DIETARY_NEEDS.name, "DOCUMENTS" -> DIETARY_NEEDS
            else -> FOOD_SUPPLIES
        }
    }
}

data class ReadinessChecklistItem(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val category: ChecklistCategory,
    val isCompleted: Boolean = false,
    val isCustom: Boolean = false,
    val priority: Int = 1 // 1 = Essential, 2 = Recommended, 3 = Extended
)
