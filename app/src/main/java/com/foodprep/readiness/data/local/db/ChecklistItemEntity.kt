package com.foodprep.readiness.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checklist_items")
data class ChecklistItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String,
    val category: String,
    val isCompleted: Boolean,
    val isCustom: Boolean,
    val priority: Int
)
