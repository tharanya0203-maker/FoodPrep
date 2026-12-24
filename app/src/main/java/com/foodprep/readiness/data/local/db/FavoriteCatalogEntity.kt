package com.foodprep.readiness.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_catalog_entries")
data class FavoriteCatalogEntity(
    @PrimaryKey
    val entryId: String,
    val savedAtEpochMillis: Long = System.currentTimeMillis()
)
