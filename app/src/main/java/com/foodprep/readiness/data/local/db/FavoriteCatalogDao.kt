package com.foodprep.readiness.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteCatalogDao {
    @Query("SELECT entryId FROM favorite_catalog_entries ORDER BY savedAtEpochMillis DESC")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entry: FavoriteCatalogEntity)

    @Query("DELETE FROM favorite_catalog_entries WHERE entryId = :entryId")
    suspend fun removeFavorite(entryId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_catalog_entries WHERE entryId = :entryId)")
    suspend fun isFavorite(entryId: String): Boolean
}
