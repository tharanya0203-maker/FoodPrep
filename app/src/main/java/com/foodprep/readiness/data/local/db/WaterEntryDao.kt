package com.foodprep.readiness.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterEntryDao {
    @Query("SELECT * FROM water_entries ORDER BY lastRotatedEpochDay ASC, label ASC")
    fun observeAll(): Flow<List<WaterEntryEntity>>

    @Query("SELECT * FROM water_entries ORDER BY lastRotatedEpochDay ASC, label ASC")
    suspend fun getAll(): List<WaterEntryEntity>

    @Query("SELECT COUNT(*) FROM water_entries")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WaterEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<WaterEntryEntity>)

    @Query("UPDATE water_entries SET containerCount = CASE WHEN (containerCount + :delta) < 0 THEN 0 ELSE (containerCount + :delta) END WHERE id = :id")
    suspend fun adjustContainers(id: Long, delta: Int)

    @Query("DELETE FROM water_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM water_entries")
    suspend fun deleteAll()
}
