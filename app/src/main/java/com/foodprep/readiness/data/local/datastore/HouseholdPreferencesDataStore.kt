package com.foodprep.readiness.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ThemeMode
import com.foodprep.readiness.domain.model.UnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.householdDataStore by preferencesDataStore(name = "household_preferences")

class HouseholdPreferencesDataStore(private val context: Context) {

    private object Keys {
        val ADULTS = intPreferencesKey("adults")
        val CHILDREN = intPreferencesKey("children")
        val PETS = intPreferencesKey("pets")
        val TARGET_DAYS = intPreferencesKey("target_days")
        val CALORIES_ADULT = intPreferencesKey("calories_adult")
        val CALORIES_CHILD = intPreferencesKey("calories_child")
        val WATER_LITERS_PERSON = doublePreferencesKey("water_liters_person")
        val PET_WATER_LITERS = doublePreferencesKey("pet_water_liters")
        val EXPIRY_WARNING_DAYS = intPreferencesKey("expiry_warning_days")
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val EXPIRY_REMINDERS = booleanPreferencesKey("expiry_reminders_enabled")
    }

    val settingsFlow: Flow<HouseholdSettings> = context.householdDataStore.data.map { prefs ->
        prefs.toHouseholdSettings()
    }

    suspend fun getSettings(): HouseholdSettings = settingsFlow.first()

    suspend fun update(transform: (HouseholdSettings) -> HouseholdSettings) {
        context.householdDataStore.edit { prefs ->
            val updated = transform(prefs.toHouseholdSettings())
            prefs[Keys.ADULTS] = updated.adults.coerceIn(0, 20)
            prefs[Keys.CHILDREN] = updated.children.coerceIn(0, 20)
            prefs[Keys.PETS] = updated.pets.coerceIn(0, 20)
            prefs[Keys.TARGET_DAYS] = updated.targetDays.coerceIn(1, 730)
            prefs[Keys.CALORIES_ADULT] = updated.caloriesPerAdultPerDay.coerceIn(1200, 4500)
            prefs[Keys.CALORIES_CHILD] = updated.caloriesPerChildPerDay.coerceIn(800, 3500)
            prefs[Keys.WATER_LITERS_PERSON] = updated.waterLitersPerPersonPerDay.coerceIn(1.5, 12.0)
            prefs[Keys.PET_WATER_LITERS] = updated.petWaterLitersPerDay.coerceIn(0.2, 10.0)
            prefs[Keys.EXPIRY_WARNING_DAYS] = updated.expiryWarningDays.coerceIn(7, 180)
            prefs[Keys.UNIT_SYSTEM] = updated.unitSystem.name
            prefs[Keys.THEME_MODE] = updated.themeMode.name
            prefs[Keys.EXPIRY_REMINDERS] = updated.expiryRemindersEnabled
        }
    }

    private fun Preferences.toHouseholdSettings(): HouseholdSettings = HouseholdSettings(
        adults = this[Keys.ADULTS] ?: 2,
        children = this[Keys.CHILDREN] ?: 1,
        pets = this[Keys.PETS] ?: 0,
        targetDays = this[Keys.TARGET_DAYS] ?: 14,
        caloriesPerAdultPerDay = this[Keys.CALORIES_ADULT] ?: 2000,
        caloriesPerChildPerDay = this[Keys.CALORIES_CHILD] ?: 1400,
        waterLitersPerPersonPerDay = this[Keys.WATER_LITERS_PERSON] ?: 3.8,
        petWaterLitersPerDay = this[Keys.PET_WATER_LITERS] ?: 1.0,
        expiryWarningDays = this[Keys.EXPIRY_WARNING_DAYS] ?: 30,
        unitSystem = this[Keys.UNIT_SYSTEM]?.let { UnitSystem.fromName(it) } ?: UnitSystem.METRIC,
        themeMode = this[Keys.THEME_MODE]?.let { ThemeMode.fromName(it) } ?: ThemeMode.SYSTEM,
        expiryRemindersEnabled = this[Keys.EXPIRY_REMINDERS] ?: true
    )
}
