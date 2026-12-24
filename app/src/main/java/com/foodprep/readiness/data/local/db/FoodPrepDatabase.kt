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
        ChecklistItemEntity::class,
        EmergencyFoodEntryEntity::class,
        FavoriteCatalogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class FoodPrepDatabase : RoomDatabase() {
    abstract fun foodItemDao(): FoodItemDao
    abstract fun waterEntryDao(): WaterEntryDao
    abstract fun checklistDao(): ChecklistDao
    abstract fun emergencyFoodCatalogDao(): EmergencyFoodCatalogDao
    abstract fun favoriteCatalogDao(): FavoriteCatalogDao

    companion object {
        const val DATABASE_NAME = "foodprep.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE food_items ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS emergency_food_catalog (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        prepCategoryId TEXT NOT NULL,
                        pantryCategory TEXT NOT NULL,
                        description TEXT NOT NULL,
                        storageInstructions TEXT NOT NULL,
                        shelfLifeConditions TEXT NOT NULL,
                        preparationSteps TEXT NOT NULL,
                        equipmentNeeded TEXT NOT NULL,
                        allergens TEXT NOT NULL,
                        dietaryTags TEXT NOT NULL,
                        noCookReady INTEGER NOT NULL,
                        sourceNote TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS favorite_catalog_entries (
                        entryId TEXT NOT NULL PRIMARY KEY,
                        savedAtEpochMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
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
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            database.foodItemDao().insertAll(SeedData.starterFoodItems())
                            database.waterEntryDao().insertAll(SeedData.starterWaterEntries())
                            database.checklistDao().insertAll(SeedData.starterChecklistItems())
                            database.emergencyFoodCatalogDao().insertAll(EmergencyFoodCatalogSeed.entries)
                            listOf("cat_peanut_butter", "cat_white_rice", "cat_canned_beans").forEach { id ->
                                database.favoriteCatalogDao().addFavorite(FavoriteCatalogEntity(entryId = id))
                            }
                        }
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            if (database.emergencyFoodCatalogDao().count() < EmergencyFoodCatalogSeed.entries.size) {
                                database.emergencyFoodCatalogDao().insertAll(EmergencyFoodCatalogSeed.entries)
                            }
                        }
                    }
                })
                .build()
            return database
        }
    }
}
