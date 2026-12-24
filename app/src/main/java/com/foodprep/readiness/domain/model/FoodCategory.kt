package com.foodprep.readiness.domain.model

enum class FoodCategory(val displayName: String) {
    GRAINS("Grains & Rice"),
    PROTEIN("Protein & Beans"),
    CANNED("Canned Goods"),
    FREEZE_DRIED("Freeze-Dried"),
    SNACKS("Snacks & Energy"),
    DAIRY("Dairy & Powdered Milk"),
    PRODUCE("Dried Produce"),
    OILS_FATS("Oils & Fats"),
    STAPLES("Spices & Staples"),
    INFANT_SPECIAL("Infant / Special Diet");

    companion object {
        fun fromName(raw: String): FoodCategory =
            entries.firstOrNull { it.name == raw } ?: CANNED
    }
}
