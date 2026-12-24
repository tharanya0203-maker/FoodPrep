package com.foodprep.readiness.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyFoodCatalogDao {
    @Query("SELECT * FROM emergency_food_catalog ORDER BY prepCategoryId ASC, name ASC")
    fun observeAll(): Flow<List<EmergencyFoodEntryEntity>>

    @Query("SELECT * FROM emergency_food_catalog WHERE prepCategoryId = :prepCategoryId ORDER BY name ASC")
    fun observeByCategory(prepCategoryId: String): Flow<List<EmergencyFoodEntryEntity>>

    @Query("SELECT * FROM emergency_food_catalog WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<EmergencyFoodEntryEntity?>

    @Query("SELECT COUNT(*) FROM emergency_food_catalog")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entries: List<EmergencyFoodEntryEntity>)
}
