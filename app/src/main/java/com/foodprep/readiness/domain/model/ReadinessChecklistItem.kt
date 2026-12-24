package com.foodprep.readiness.domain.model

enum class ChecklistCategory(val displayName: String) {
    COOKING_POWER("Cooking & Power"),
    GEAR_TOOLS("Gear & Tools"),
    SANITATION("Sanitation & Safety"),
    DOCUMENTS("Documents & Comms"),
    ROTATION("FIFO Rotation"),
    GO_BAG("Evacuation Go-Bag");

    companion object {
        fun fromName(raw: String): ChecklistCategory =
            entries.firstOrNull { it.name == raw } ?: GEAR_TOOLS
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
