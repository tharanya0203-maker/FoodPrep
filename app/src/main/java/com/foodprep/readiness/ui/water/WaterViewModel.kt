package com.foodprep.readiness.ui.water

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.WaterEntry
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import com.foodprep.readiness.domain.repository.SettingsRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WaterUiState(
    val entries: List<WaterEntry> = emptyList(),
    val totalLiters: Double = 0.0,
    val targetLiters: Double = 1.0,
    val daysCovered: Double = 0.0,
    val settings: HouseholdSettings = HouseholdSettings()
)

class WaterViewModel(
    private val repository: FoodPrepRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<WaterUiState> = combine(
        repository.observeWaterEntries(),
        settingsRepository.observeSettings()
    ) { entries, settings ->
        val total = entries.sumOf { it.totalLiters }
        WaterUiState(
            entries = entries,
            totalLiters = total,
            targetLiters = settings.targetTotalWaterLiters,
            daysCovered = total / settings.dailyWaterLitersNeed,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WaterUiState()
    )

    fun saveEntry(entry: WaterEntry) {
        viewModelScope.launch {
            repository.upsertWaterEntry(entry)
        }
    }

    fun adjustContainers(id: Long, delta: Int) {
        viewModelScope.launch {
            repository.adjustWaterContainers(id, delta)
        }
    }

    fun markRotatedToday(entry: WaterEntry) {
        viewModelScope.launch {
            repository.upsertWaterEntry(entry.copy(lastRotatedEpochDay = LocalDate.now().toEpochDay()))
        }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteWaterEntry(id)
        }
    }

    companion object {
        fun factory(
            repository: FoodPrepRepository,
            settingsRepository: SettingsRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WaterViewModel(repository, settingsRepository) as T
            }
        }
    }
}
