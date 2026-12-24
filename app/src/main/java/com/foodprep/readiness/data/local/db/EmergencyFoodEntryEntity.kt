package com.foodprep.readiness.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_food_catalog")
data class EmergencyFoodEntryEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val prepCategoryId: String,
    val pantryCategory: String,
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
