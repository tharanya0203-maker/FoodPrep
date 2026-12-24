package com.foodprep.readiness.domain.repository

import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ThemeMode
import com.foodprep.readiness.domain.model.UnitSystem
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<HouseholdSettings>
    suspend fun getSettings(): HouseholdSettings
    suspend fun updateSettings(transform: (HouseholdSettings) -> HouseholdSettings)
    suspend fun updateThemeMode(mode: ThemeMode)
    suspend fun updateUnitSystem(system: UnitSystem)
    suspend fun updateExpiryReminders(enabled: Boolean)
}
