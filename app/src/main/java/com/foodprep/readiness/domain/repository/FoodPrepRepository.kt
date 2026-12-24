package com.foodprep.readiness.domain.repository

import com.foodprep.readiness.domain.model.EmergencyFoodEntry
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.PrepCategory
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.WaterEntry
import kotlinx.coroutines.flow.Flow

interface FoodPrepRepository {
    fun observeFoodItems(): Flow<List<FoodItem>>
    suspend fun getAllFoodItems(): List<FoodItem>
    suspend fun upsertFoodItem(item: FoodItem): Long
    suspend fun deleteFoodItem(id: Long)
    suspend fun adjustFoodQuantity(id: Long, delta: Double)
    suspend fun setFoodFavorite(id: Long, isFavorite: Boolean)

    fun observeWaterEntries(): Flow<List<WaterEntry>>
    suspend fun getAllWaterEntries(): List<WaterEntry>
    suspend fun upsertWaterEntry(entry: WaterEntry): Long
    suspend fun deleteWaterEntry(id: Long)
    suspend fun adjustWaterContainers(id: Long, delta: Int)

    fun observeChecklistItems(): Flow<List<ReadinessChecklistItem>>
    suspend fun upsertChecklistItem(item: ReadinessChecklistItem): Long
    suspend fun setChecklistCompleted(id: Long, completed: Boolean)
    suspend fun deleteChecklistItem(id: Long)
    suspend fun resetChecklistCompletion()

    suspend fun clearAllInventory()
    suspend fun restoreStarterData()

    fun observeEmergencyCatalog(): Flow<List<EmergencyFoodEntry>>
    fun observeCatalogByCategory(prepCategory: PrepCategory): Flow<List<EmergencyFoodEntry>>
    fun observeCatalogEntry(id: String): Flow<EmergencyFoodEntry?>

    fun observeFavoriteCatalogIds(): Flow<Set<String>>
    suspend fun toggleCatalogFavorite(entryId: String)
}
