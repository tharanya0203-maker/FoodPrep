package com.foodprep.readiness.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ThemeMode
import com.foodprep.readiness.domain.model.UnitSystem
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import com.foodprep.readiness.domain.repository.SettingsRepository
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import com.foodprep.readiness.notifications.ExpiryCheckWorker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val foodPrepRepository: FoodPrepRepository,
    private val settingsRepository: SettingsRepository,
    private val calculator: ReadinessCalculator
) : ViewModel() {

    val settings: StateFlow<HouseholdSettings> = settingsRepository.observeSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HouseholdSettings()
        )

    fun adjustAdults(delta: Int) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(adults = (it.adults + delta).coerceIn(0, 20)) }
        }
    }

    fun adjustChildren(delta: Int) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(children = (it.children + delta).coerceIn(0, 20)) }
        }
    }

    fun adjustPets(delta: Int) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(pets = (it.pets + delta).coerceIn(0, 20)) }
        }
    }

    fun setTargetDays(days: Int) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(targetDays = days) }
        }
    }

    fun setWarningDays(days: Int) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(expiryWarningDays = days) }
        }
    }

    fun setUnitSystem(system: UnitSystem) {
        viewModelScope.launch {
            settingsRepository.updateUnitSystem(system)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.updateThemeMode(mode)
        }
    }

    fun setExpiryReminders(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateExpiryReminders(enabled)
            if (enabled) {
                ExpiryCheckWorker.schedule(context.applicationContext)
            } else {
                ExpiryCheckWorker.cancel(context.applicationContext)
            }
        }
    }

    fun restoreStarterData() {
        viewModelScope.launch {
            foodPrepRepository.restoreStarterData()
        }
    }

    fun clearAllInventory() {
        viewModelScope.launch {
            foodPrepRepository.clearAllInventory()
        }
    }

    suspend fun generateExportReport(): String {
        val food = foodPrepRepository.getAllFoodItems()
        val water = foodPrepRepository.getAllWaterEntries()
        val checklist = foodPrepRepository.observeChecklistItems().first()
        val currentSettings = settingsRepository.getSettings()
        val summary = calculator.calculate(food, water, checklist, currentSettings)
        return calculator.buildExportReport(summary, food, water, checklist, currentSettings)
    }

    companion object {
        fun factory(
            foodPrepRepository: FoodPrepRepository,
            settingsRepository: SettingsRepository,
            calculator: ReadinessCalculator
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(foodPrepRepository, settingsRepository, calculator) as T
            }
        }
    }
}
