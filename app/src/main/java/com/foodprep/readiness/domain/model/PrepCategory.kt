package com.foodprep.readiness.domain.model

enum class PrepCategory(
    val id: String,
    val title: String,
    val shortTitle: String,
    val description: String,
    val matchingFoodCategories: Set<FoodCategory>
) {
    READY_TO_EAT(
        id = "ready_to_eat",
        title = "Ready-to-Eat Foods",
        shortTitle = "Ready-to-Eat",
        description = "No cooking or power needed — energy bars, nut butter, trail mix, and instant pouches.",
        matchingFoodCategories = setOf(FoodCategory.SNACKS, FoodCategory.FREEZE_DRIED, FoodCategory.OILS_FATS)
    ),
    SHELF_STABLE(
        id = "shelf_stable",
        title = "Shelf-Stable Foods",
        shortTitle = "Shelf-Stable",
        description = "Long-life dry staples including rice, rolled oats, dried produce, powdered milk, and spices.",
        matchingFoodCategories = setOf(FoodCategory.GRAINS, FoodCategory.DAIRY, FoodCategory.PRODUCE, FoodCategory.STAPLES)
    ),
    CANNED_FOODS(
        id = "canned_foods",
        title = "Canned Foods",
        shortTitle = "Canned Foods",
        description = "Sealed proteins, beans, soups, and vegetables built for reliable multi-year pantry rotation.",
        matchingFoodCategories = setOf(FoodCategory.CANNED, FoodCategory.PROTEIN)
    ),
    DRINKING_WATER(
        id = "drinking_water",
        title = "Drinking Water",
        shortTitle = "Water",
        description = "Sealed bottles, 5-gal jugs, emergency drums, purification filters, and safe treatment guides.",
        matchingFoodCategories = emptySet()
    ),
    BASIC_SUPPLIES(
        id = "basic_supplies",
        title = "Basic Supplies",
        shortTitle = "Supplies",
        description = "Manual can openers, camp stoves, lanterns, matches, disposable tableware, and safety gear.",
        matchingFoodCategories = emptySet()
    ),
    SPECIAL_DIETARY(
        id = "special_dietary",
        title = "Special Dietary Needs",
        shortTitle = "Special Diet",
        description = "Infant formula, allergy-safe snacks, low-sodium staples, gluten-free, and diabetic reserves.",
        matchingFoodCategories = setOf(FoodCategory.INFANT_SPECIAL)
    ),
    FOOD_STORAGE(
        id = "food_storage",
        title = "Food Storage",
        shortTitle = "Storage",
        description = "Mylar bags, O2 absorbers, cool dark storage zones, FIFO labeling, and pest protection.",
        matchingFoodCategories = emptySet()
    ),
    MEAL_PLANNING(
        id = "meal_planning",
        title = "Meal Planning",
        shortTitle = "Meal Plans",
        description = "Balanced calorie targets, 3-to-30-day emergency menus, and practical no-power meal ideas.",
        matchingFoodCategories = emptySet()
    );

    companion object {
        fun fromId(id: String?): PrepCategory =
            entries.firstOrNull { it.id == id } ?: READY_TO_EAT
    }
}
