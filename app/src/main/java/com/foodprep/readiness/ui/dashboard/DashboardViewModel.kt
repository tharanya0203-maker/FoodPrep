package com.foodprep.readiness.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ReadinessSummary
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import com.foodprep.readiness.domain.repository.SettingsRepository
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val summary: ReadinessSummary? = null,
    val settings: HouseholdSettings = HouseholdSettings(),
    val isLoading: Boolean = true
)

class DashboardViewModel(
    foodPrepRepository: FoodPrepRepository,
    settingsRepository: SettingsRepository,
    private val calculator: ReadinessCalculator
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        foodPrepRepository.observeFoodItems(),
        foodPrepRepository.observeWaterEntries(),
        foodPrepRepository.observeChecklistItems(),
        settingsRepository.observeSettings()
    ) { foodItems, waterEntries, checklistItems, settings ->
        DashboardUiState(
            summary = calculator.calculate(
                foodItems = foodItems,
                waterEntries = waterEntries,
                checklistItems = checklistItems,
                settings = settings
            ),
            settings = settings,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    companion object {
        fun factory(
            foodPrepRepository: FoodPrepRepository,
            settingsRepository: SettingsRepository,
            calculator: ReadinessCalculator
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DashboardViewModel(foodPrepRepository, settingsRepository, calculator) as T
            }
        }
    }
}
