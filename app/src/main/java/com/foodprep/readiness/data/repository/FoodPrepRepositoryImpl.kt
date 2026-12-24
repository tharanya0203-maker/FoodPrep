package com.foodprep.readiness.data.repository

import androidx.room.withTransaction
import com.foodprep.readiness.data.local.db.FavoriteCatalogEntity
import com.foodprep.readiness.data.local.db.FoodPrepDatabase
import com.foodprep.readiness.data.local.db.SeedData
import com.foodprep.readiness.data.mapper.toDomain
import com.foodprep.readiness.data.mapper.toEntity
import com.foodprep.readiness.domain.model.EmergencyFoodEntry
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.PrepCategory
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.WaterEntry
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FoodPrepRepositoryImpl(
    private val database: FoodPrepDatabase
) : FoodPrepRepository {

    private val foodDao = database.foodItemDao()
    private val waterDao = database.waterEntryDao()
    private val checklistDao = database.checklistDao()
    private val catalogDao = database.emergencyFoodCatalogDao()
    private val favoriteCatalogDao = database.favoriteCatalogDao()

    override fun observeFoodItems(): Flow<List<FoodItem>> =
        foodDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllFoodItems(): List<FoodItem> =
        foodDao.getAll().map { it.toDomain() }

    override suspend fun upsertFoodItem(item: FoodItem): Long =
        foodDao.upsert(item.copy(updatedAtEpochMillis = System.currentTimeMillis()).toEntity())

    override suspend fun deleteFoodItem(id: Long) {
        foodDao.deleteById(id)
    }

    override suspend fun adjustFoodQuantity(id: Long, delta: Double) {
        foodDao.adjustQuantity(id, delta, System.currentTimeMillis())
    }

    override suspend fun setFoodFavorite(id: Long, isFavorite: Boolean) {
        foodDao.setFavorite(id, isFavorite, System.currentTimeMillis())
    }

    override fun observeWaterEntries(): Flow<List<WaterEntry>> =
        waterDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllWaterEntries(): List<WaterEntry> =
        waterDao.getAll().map { it.toDomain() }

    override suspend fun upsertWaterEntry(entry: WaterEntry): Long =
        waterDao.upsert(entry.toEntity())

    override suspend fun deleteWaterEntry(id: Long) {
        waterDao.deleteById(id)
    }

    override suspend fun adjustWaterContainers(id: Long, delta: Int) {
        waterDao.adjustContainers(id, delta)
    }

    override fun observeChecklistItems(): Flow<List<ReadinessChecklistItem>> =
        checklistDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun upsertChecklistItem(item: ReadinessChecklistItem): Long =
        checklistDao.upsert(item.toEntity())

    override suspend fun setChecklistCompleted(id: Long, completed: Boolean) {
        checklistDao.setCompleted(id, completed)
    }

    override suspend fun deleteChecklistItem(id: Long) {
        checklistDao.deleteById(id)
    }

    override suspend fun resetChecklistCompletion() {
        checklistDao.resetAllCompletion()
    }

    override suspend fun clearAllInventory() {
        database.withTransaction {
            foodDao.deleteAll()
            waterDao.deleteAll()
        }
    }

    override suspend fun restoreStarterData() {
        database.withTransaction {
            foodDao.deleteAll()
            waterDao.deleteAll()
            checklistDao.deleteAll()
            foodDao.insertAll(SeedData.starterFoodItems())
            waterDao.insertAll(SeedData.starterWaterEntries())
            checklistDao.insertAll(SeedData.starterChecklistItems())
        }
    }

    override fun observeEmergencyCatalog(): Flow<List<EmergencyFoodEntry>> =
        catalogDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeCatalogByCategory(prepCategory: PrepCategory): Flow<List<EmergencyFoodEntry>> =
        catalogDao.observeByCategory(prepCategory.id).map { list -> list.map { it.toDomain() } }

    override fun observeCatalogEntry(id: String): Flow<EmergencyFoodEntry?> =
        catalogDao.observeById(id).map { it?.toDomain() }

    override fun observeFavoriteCatalogIds(): Flow<Set<String>> =
        favoriteCatalogDao.observeFavoriteIds().map { it.toSet() }

    override suspend fun toggleCatalogFavorite(entryId: String) {
        if (favoriteCatalogDao.isFavorite(entryId)) {
            favoriteCatalogDao.removeFavorite(entryId)
        } else {
            favoriteCatalogDao.addFavorite(FavoriteCatalogEntity(entryId = entryId))
        }
    }
}
