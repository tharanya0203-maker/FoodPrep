package com.foodprep.readiness.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        FoodItemEntity::class,
        WaterEntryEntity::class,
        ChecklistItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FoodPrepDatabase : RoomDatabase() {
    abstract fun foodItemDao(): FoodItemDao
    abstract fun waterEntryDao(): WaterEntryDao
    abstract fun checklistDao(): ChecklistDao

    companion object {
        const val DATABASE_NAME = "foodprep.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE food_items ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile
        private var instance: FoodPrepDatabase? = null

        fun getInstance(context: Context): FoodPrepDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): FoodPrepDatabase {
            lateinit var database: FoodPrepDatabase
            database = Room.databaseBuilder(
                context,
                FoodPrepDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            database.foodItemDao().insertAll(SeedData.starterFoodItems())
                            database.waterEntryDao().insertAll(SeedData.starterWaterEntries())
                            database.checklistDao().insertAll(SeedData.starterChecklistItems())
                        }
                    }
                })
                .build()
            return database
        }
    }
}
