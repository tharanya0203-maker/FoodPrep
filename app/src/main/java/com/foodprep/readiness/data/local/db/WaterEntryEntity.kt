package com.foodprep.readiness.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_entries")
data class WaterEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val label: String,
    val sourceType: String,
    val containerCount: Int,
    val litersPerContainer: Double,
    val lastRotatedEpochDay: Long,
    val rotationIntervalDays: Int,
    val treated: Boolean,
    val storageLocation: String,
    val notes: String
)
