package com.foodprep.readiness.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.readiness.domain.model.EmergencyFoodEntry
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ReadinessSummary
import com.foodprep.readiness.domain.model.findBestMatchFor
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import com.foodprep.readiness.domain.repository.SettingsRepository
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val summary: ReadinessSummary? = null,
    val settings: HouseholdSettings = HouseholdSettings(),
    val searchQuery: String = "",
    val searchResults: List<FoodItem> = emptyList(),
    val featuredItems: List<FoodItem> = emptyList(),
    val favoriteItems: List<FoodItem> = emptyList(),
    val categoryCounts: Map<FoodCategory, Int> = emptyMap(),
    val catalogEntries: List<EmergencyFoodEntry> = emptyList(),
    val isLoading: Boolean = true
)

class DashboardViewModel(
    private val foodPrepRepository: FoodPrepRepository,
    settingsRepository: SettingsRepository,
    private val calculator: ReadinessCalculator
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<DashboardUiState> = combine(
        foodPrepRepository.observeFoodItems(),
        foodPrepRepository.observeWaterEntries(),
        foodPrepRepository.observeChecklistItems(),
        settingsRepository.observeSettings(),
        combine(searchQuery, foodPrepRepository.observeEmergencyCatalog()) { q, catalog -> q to catalog }
    ) { foodItems, waterEntries, checklistItems, settings, (query, catalog) ->
        val trimmed = query.trim().lowercase()
        val matching = if (trimmed.isEmpty()) {
            emptyList()
        } else {
            foodItems.filter { item ->
                item.name.lowercase().contains(trimmed) ||
                    item.category.displayName.lowercase().contains(trimmed) ||
                    item.storageLocation.displayName.lowercase().contains(trimmed) ||
                    item.notes.lowercase().contains(trimmed) ||
                    item.lotOrBarcode.lowercase().contains(trimmed)
            }
        }

        val favorites = foodItems.filter { it.isFavorite }
        // Feature highest-calorie shelf-stable essentials first for high utility
        val featured = foodItems
            .sortedWith(
                compareByDescending<FoodItem> { it.isFavorite }
                    .thenByDescending { it.totalCalories }
            )
            .take(5)

        val counts = foodItems.groupingBy { it.category }.eachCount()

        DashboardUiState(
            summary = calculator.calculate(
                foodItems = foodItems,
                waterEntries = waterEntries,
                checklistItems = checklistItems,
                settings = settings
            ),
            settings = settings,
            searchQuery = query,
            searchResults = matching,
            featuredItems = featured,
            favoriteItems = favorites,
            categoryCounts = counts,
            catalogEntries = catalog,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun clearSearch() {
        searchQuery.value = ""
    }

    fun toggleFavorite(item: FoodItem) {
        viewModelScope.launch {
            foodPrepRepository.setFoodFavorite(item.id, !item.isFavorite)
        }
    }

    fun matchCatalogId(item: FoodItem): String? =
        uiState.value.catalogEntries.findBestMatchFor(item)?.id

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
