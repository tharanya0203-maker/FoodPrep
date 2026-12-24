package com.foodprep.readiness.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val caloriesPerUnit: Int,
    val expiryDateEpochDay: Long,
    val storageLocation: String,
    val lotOrBarcode: String,
    val notes: String,
    val isFavorite: Boolean = false,
    val updatedAtEpochMillis: Long
)
