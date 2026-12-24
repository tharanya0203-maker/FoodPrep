package com.foodprep.readiness.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.readiness.domain.model.EmergencyFoodEntry
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.PrepCategory
import com.foodprep.readiness.domain.model.StorageLocation
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FoodDatabaseUiState(
    val entries: List<EmergencyFoodEntry> = emptyList(),
    val totalCatalogCount: Int = 0,
    val favoriteIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val selectedCategory: PrepCategory? = null,
    val noCookOnly: Boolean = false
)

class FoodDatabaseViewModel(
    private val repository: FoodPrepRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<PrepCategory?>(null)
    private val noCookOnly = MutableStateFlow(false)

    val allEntries: StateFlow<List<EmergencyFoodEntry>> = repository.observeEmergencyCatalog()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun observeEntry(entryId: String): Flow<EmergencyFoodEntry?> =
        repository.observeCatalogEntry(entryId)

    val uiState: StateFlow<FoodDatabaseUiState> = combine(
        allEntries,
        repository.observeFavoriteCatalogIds(),
        searchQuery,
        selectedCategory,
        noCookOnly
    ) { entriesList, favoriteIds, query, category, onlyNoCook ->
        val trimmed = query.trim().lowercase()
        val filtered = entriesList.filter { entry ->
            val matchesQuery = trimmed.isEmpty() ||
                entry.name.lowercase().contains(trimmed) ||
                entry.description.lowercase().contains(trimmed) ||
                entry.allergens.lowercase().contains(trimmed) ||
                entry.dietaryTags.lowercase().contains(trimmed) ||
                entry.equipmentNeeded.lowercase().contains(trimmed) ||
                entry.storageInstructions.lowercase().contains(trimmed)

            val matchesCategory = category == null || entry.prepCategory == category
            val matchesCook = !onlyNoCook || entry.noCookReady
            matchesQuery && matchesCategory && matchesCook
        }
        FoodDatabaseUiState(
            entries = filtered,
            totalCatalogCount = entriesList.size,
            favoriteIds = favoriteIds,
            searchQuery = query,
            selectedCategory = category,
            noCookOnly = onlyNoCook
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FoodDatabaseUiState()
    )

    fun onSearchQueryChange(value: String) {
        searchQuery.value = value
    }

    fun selectCategory(category: PrepCategory?) {
        selectedCategory.value = category
    }

    fun toggleNoCookOnly() {
        noCookOnly.value = !noCookOnly.value
    }

    fun toggleFavorite(entryId: String) {
        viewModelScope.launch {
            repository.toggleCatalogFavorite(entryId)
        }
    }

    fun addEntryToPantry(entry: EmergencyFoodEntry) {
        viewModelScope.launch {
            repository.upsertFoodItem(
                FoodItem(
                    name = entry.name,
                    category = entry.pantryCategory,
                    quantity = 1.0,
                    unit = "unit",
                    caloriesPerUnit = 0, // User enters exact kcal from product label
                    expiryDateEpochDay = LocalDate.now().plusDays(180).toEpochDay(),
                    storageLocation = StorageLocation.PANTRY,
                    notes = "Added from offline food database — update quantity, kcal, and printed date from package."
                )
            )
        }
    }

    companion object {
        fun factory(repository: FoodPrepRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FoodDatabaseViewModel(repository) as T
                }
            }
    }
}
