package com.foodprep.readiness.domain.model

data class EmergencyFoodEntry(
    val id: String,
    val name: String,
    val prepCategory: PrepCategory,
    val pantryCategory: FoodCategory,
    val description: String,
    val storageInstructions: String,
    val shelfLifeConditions: String,
    val preparationSteps: String,
    val equipmentNeeded: String,
    val allergens: String,
    val dietaryTags: String,
    val noCookReady: Boolean,
    val sourceNote: String
)
