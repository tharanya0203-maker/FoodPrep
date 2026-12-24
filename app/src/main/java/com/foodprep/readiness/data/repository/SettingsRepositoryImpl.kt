package com.foodprep.readiness.data.repository

import com.foodprep.readiness.data.local.datastore.HouseholdPreferencesDataStore
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ThemeMode
import com.foodprep.readiness.domain.model.UnitSystem
import com.foodprep.readiness.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val dataStore: HouseholdPreferencesDataStore
) : SettingsRepository {

    override fun observeSettings(): Flow<HouseholdSettings> = dataStore.settingsFlow

    override suspend fun getSettings(): HouseholdSettings = dataStore.getSettings()

    override suspend fun updateSettings(transform: (HouseholdSettings) -> HouseholdSettings) {
        dataStore.update(transform)
    }

    override suspend fun updateThemeMode(mode: ThemeMode) {
        dataStore.update { it.copy(themeMode = mode) }
    }

    override suspend fun updateUnitSystem(system: UnitSystem) {
        dataStore.update { it.copy(unitSystem = system) }
    }

    override suspend fun updateExpiryReminders(enabled: Boolean) {
        dataStore.update { it.copy(expiryRemindersEnabled = enabled) }
    }
}
