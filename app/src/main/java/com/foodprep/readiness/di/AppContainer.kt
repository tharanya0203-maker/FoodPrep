package com.foodprep.readiness.di

import android.content.Context
import com.foodprep.readiness.data.local.datastore.HouseholdPreferencesDataStore
import com.foodprep.readiness.data.local.db.FoodPrepDatabase
import com.foodprep.readiness.data.repository.FoodPrepRepositoryImpl
import com.foodprep.readiness.data.repository.SettingsRepositoryImpl
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import com.foodprep.readiness.domain.repository.SettingsRepository
import com.foodprep.readiness.domain.usecase.ReadinessCalculator

class AppContainer(context: Context) {
    private val database: FoodPrepDatabase by lazy { FoodPrepDatabase.getInstance(context) }
    private val preferencesDataStore: HouseholdPreferencesDataStore by lazy {
        HouseholdPreferencesDataStore(context)
    }

    val foodPrepRepository: FoodPrepRepository by lazy {
        FoodPrepRepositoryImpl(database)
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(preferencesDataStore)
    }

    val readinessCalculator: ReadinessCalculator by lazy {
        ReadinessCalculator()
    }
}
