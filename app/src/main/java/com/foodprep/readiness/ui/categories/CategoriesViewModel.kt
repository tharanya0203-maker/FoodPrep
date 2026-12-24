package com.foodprep.readiness.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.readiness.domain.model.EmergencyFoodEntry
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.PrepCategory
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.ReadinessSummary
import com.foodprep.readiness.domain.model.WaterEntry
import com.foodprep.readiness.domain.model.findBestMatchFor
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import com.foodprep.readiness.domain.repository.SettingsRepository
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoriesUiState(
    val foodItems: List<FoodItem> = emptyList(),
    val waterEntries: List<WaterEntry> = emptyList(),
    val checklistItems: List<ReadinessChecklistItem> = emptyList(),
    val catalogEntries: List<EmergencyFoodEntry> = emptyList(),
    val favoriteCatalogIds: Set<String> = emptySet(),
    val settings: HouseholdSettings = HouseholdSettings(),
    val summary: ReadinessSummary? = null
) {
    fun foodItemsFor(category: PrepCategory): List<FoodItem> =
        if (category.matchingFoodCategories.isEmpty()) emptyList()
        else foodItems.filter { it.category in category.matchingFoodCategories }

    fun catalogEntriesFor(category: PrepCategory): List<EmergencyFoodEntry> =
        catalogEntries.filter { it.prepCategory == category }

    fun liveCountLabel(category: PrepCategory): String = when (category) {
        PrepCategory.DRINKING_WATER -> {
            val total = waterEntries.sumOf { it.totalLiters }
            ReadinessCalculator.formatVolume(total, settings.unitSystem)
        }
        PrepCategory.BASIC_SUPPLIES -> "${checklistItems.size} tasks"
        PrepCategory.FOOD_STORAGE -> {
            val zones = foodItems.map { it.storageLocation }.distinct().size
            "$zones zone${if (zones == 1) "" else "s"}"
        }
        PrepCategory.MEAL_PLANNING -> "${settings.targetDays}-day plan"
        else -> {
            val count = foodItemsFor(category).size
            "$count item${if (count == 1) "" else "s"}"
        }
    }
}

class CategoriesViewModel(
    private val foodPrepRepository: FoodPrepRepository,
    settingsRepository: SettingsRepository,
    private val calculator: ReadinessCalculator
) : ViewModel() {

    val uiState: StateFlow<CategoriesUiState> = combine(
        foodPrepRepository.observeFoodItems(),
        foodPrepRepository.observeWaterEntries(),
        foodPrepRepository.observeChecklistItems(),
        settingsRepository.observeSettings(),
        combine(
            foodPrepRepository.observeEmergencyCatalog(),
            foodPrepRepository.observeFavoriteCatalogIds()
        ) { catalog, favIds -> catalog to favIds }
    ) { foodItems, waterEntries, checklistItems, settings, (catalog, favIds) ->
        CategoriesUiState(
            foodItems = foodItems,
            waterEntries = waterEntries,
            checklistItems = checklistItems,
            catalogEntries = catalog,
            favoriteCatalogIds = favIds,
            settings = settings,
            summary = calculator.calculate(foodItems, waterEntries, checklistItems, settings)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoriesUiState()
    )

    fun toggleFavorite(item: FoodItem) {
        viewModelScope.launch {
            foodPrepRepository.setFoodFavorite(item.id, !item.isFavorite)
        }
    }

    fun toggleChecklist(item: ReadinessChecklistItem) {
        viewModelScope.launch {
            foodPrepRepository.setChecklistCompleted(item.id, !item.isCompleted)
        }
    }

    fun matchCatalogId(item: FoodItem): String? =
        uiState.value.catalogEntries.findBestMatchFor(item)?.id

    fun toggleCatalogFavorite(entryId: String) {
        viewModelScope.launch {
            foodPrepRepository.toggleCatalogFavorite(entryId)
        }
    }

    companion object {
        fun factory(
            foodPrepRepository: FoodPrepRepository,
            settingsRepository: SettingsRepository,
            calculator: ReadinessCalculator
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CategoriesViewModel(foodPrepRepository, settingsRepository, calculator) as T
            }
        }
    }
}
