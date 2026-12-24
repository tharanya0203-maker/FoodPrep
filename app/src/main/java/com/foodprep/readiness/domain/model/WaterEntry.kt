package com.foodprep.readiness.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class WaterEntry(
    val id: Long = 0L,
    val label: String,
    val sourceType: WaterSourceType,
    val containerCount: Int,
    val litersPerContainer: Double,
    val lastRotatedEpochDay: Long,
    val rotationIntervalDays: Int = sourceType.defaultRotationDays,
    val treated: Boolean = true,
    val storageLocation: StorageLocation = StorageLocation.BASEMENT,
    val notes: String = ""
) {
    val totalLiters: Double
        get() = (containerCount * litersPerContainer).coerceAtLeast(0.0)

    val nextRotationDate: LocalDate
        get() = LocalDate.ofEpochDay(lastRotatedEpochDay).plusDays(rotationIntervalDays.toLong())

    fun daysUntilRotation(today: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(today, nextRotationDate)

    fun isRotationOverdue(today: LocalDate = LocalDate.now()): Boolean =
        daysUntilRotation(today) < 0L
}
