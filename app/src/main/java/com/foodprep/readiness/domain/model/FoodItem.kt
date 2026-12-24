package com.foodprep.readiness.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class ExpiryStatus(val label: String) {
    EXPIRED("Expired"),
    URGENT("Urgent"),
    ROTATE_SOON("Rotate Soon"),
    FRESH("Fresh")
}

data class FoodItem(
    val id: Long = 0L,
    val name: String,
    val category: FoodCategory,
    val quantity: Double,
    val unit: String,
    val caloriesPerUnit: Int,
    val expiryDateEpochDay: Long,
    val storageLocation: StorageLocation,
    val lotOrBarcode: String = "",
    val notes: String = "",
    val isFavorite: Boolean = false,
    val updatedAtEpochMillis: Long = System.currentTimeMillis()
) {
    val totalCalories: Long
        get() = (quantity * caloriesPerUnit).toLong().coerceAtLeast(0L)

    val expiryDate: LocalDate
        get() = LocalDate.ofEpochDay(expiryDateEpochDay)

    fun daysUntilExpiry(today: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(today, expiryDate)

    fun expiryStatus(
        today: LocalDate = LocalDate.now(),
        warningWindowDays: Int = 30
    ): ExpiryStatus {
        val days = daysUntilExpiry(today)
        return when {
            days < 0L -> ExpiryStatus.EXPIRED
            days <= warningWindowDays -> ExpiryStatus.URGENT
            days <= warningWindowDays * 3L -> ExpiryStatus.ROTATE_SOON
            else -> ExpiryStatus.FRESH
        }
    }
}
