package com.foodprep.readiness.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.readiness.domain.model.EmergencyFoodEntry
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.findBestMatchFor
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SearchFavoritesTab {
    SEARCH,
    FAVORITES
}

data class SearchFavoritesUiState(
    val query: String = "",
    val selectedTab: SearchFavoritesTab = SearchFavoritesTab.SEARCH,
    val catalogResults: List<EmergencyFoodEntry> = emptyList(),
    val pantryResults: List<FoodItem> = emptyList(),
    val favoriteCatalogEntries: List<EmergencyFoodEntry> = emptyList(),
    val favoritePantryItems: List<FoodItem> = emptyList(),
    val favoriteCatalogIds: Set<String> = emptySet(),
    val allCatalog: List<EmergencyFoodEntry> = emptyList()
) {
    val totalFavoritesCount: Int
        get() = favoriteCatalogEntries.size + favoritePantryItems.size
}

class SearchFavoritesViewModel(
    private val repository: FoodPrepRepository
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val tabFlow = MutableStateFlow(SearchFavoritesTab.SEARCH)

    val uiState: StateFlow<SearchFavoritesUiState> = combine(
        repository.observeEmergencyCatalog(),
        repository.observeFoodItems(),
        repository.observeFavoriteCatalogIds(),
        queryFlow,
        tabFlow
    ) { catalog, pantry, favoriteIds, query, tab ->
        val trimmed = query.trim().lowercase()

        val matchedCatalog = if (trimmed.isEmpty()) {
            catalog
        } else {
            catalog.filter { entry ->
                entry.name.lowercase().contains(trimmed) ||
                    entry.prepCategory.title.lowercase().contains(trimmed) ||
                    entry.pantryCategory.displayName.lowercase().contains(trimmed) ||
                    entry.description.lowercase().contains(trimmed) ||
                    entry.dietaryTags.lowercase().contains(trimmed) ||
                    entry.allergens.lowercase().contains(trimmed) ||
                    entry.equipmentNeeded.lowercase().contains(trimmed) ||
                    entry.storageInstructions.lowercase().contains(trimmed) ||
                    entry.preparationSteps.lowercase().contains(trimmed) ||
                    (trimmed == "no-cook" && entry.noCookReady) ||
                    (trimmed == "no cook" && entry.noCookReady)
            }
        }

        val matchedPantry = if (trimmed.isEmpty()) {
            emptyList()
        } else {
            pantry.filter { item ->
                item.name.lowercase().contains(trimmed) ||
                    item.category.displayName.lowercase().contains(trimmed) ||
                    item.storageLocation.displayName.lowercase().contains(trimmed) ||
                    item.notes.lowercase().contains(trimmed) ||
                    item.lotOrBarcode.lowercase().contains(trimmed)
            }
        }

        SearchFavoritesUiState(
            query = query,
            selectedTab = tab,
            catalogResults = matchedCatalog,
            pantryResults = matchedPantry,
            favoriteCatalogEntries = catalog.filter { it.id in favoriteIds },
            favoritePantryItems = pantry.filter { it.isFavorite },
            favoriteCatalogIds = favoriteIds,
            allCatalog = catalog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchFavoritesUiState()
    )

    fun onQueryChange(value: String) {
        queryFlow.value = value
    }

    fun selectTab(tab: SearchFavoritesTab) {
        tabFlow.value = tab
    }

    fun toggleCatalogFavorite(entryId: String) {
        viewModelScope.launch {
            repository.toggleCatalogFavorite(entryId)
        }
    }

    fun togglePantryFavorite(item: FoodItem) {
        viewModelScope.launch {
            repository.setFoodFavorite(item.id, !item.isFavorite)
        }
    }

    fun matchCatalogId(item: FoodItem): String? =
        uiState.value.allCatalog.findBestMatchFor(item)?.id

    companion object {
        fun factory(repository: FoodPrepRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SearchFavoritesViewModel(repository) as T
                }
            }
    }
}
