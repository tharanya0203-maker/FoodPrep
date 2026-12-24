package com.foodprep.readiness.domain.model

enum class WaterSourceType(
    val displayName: String,
    val defaultRotationDays: Int
) {
    BOTTLED_CASE("Bottled Cases", 365),
    FIVE_GAL_JUG("5-Gal Jugs", 180),
    BARREL_55_GAL("55-Gal Drum", 180),
    WATER_HEATER("Water Heater Reserve", 365),
    COLLAPSIBLE_CUBE("Collapsible Containers", 180),
    RAIN_CISTERN("Treated Rain / Cistern", 90);

    companion object {
        fun fromName(raw: String): WaterSourceType =
            entries.firstOrNull { it.name == raw } ?: BOTTLED_CASE
    }
}
