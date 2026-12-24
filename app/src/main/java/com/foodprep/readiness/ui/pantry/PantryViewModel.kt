package com.foodprep.readiness.ui.pantry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.readiness.domain.model.EmergencyFoodEntry
import com.foodprep.readiness.domain.model.ExpiryStatus
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.findBestMatchFor
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import com.foodprep.readiness.domain.repository.SettingsRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PantryExpiryFilter(val label: String) {
    ALL("All"),
    FAVORITES("Favorites"),
    EXPIRING("Expiring Soon"),
    EXPIRED("Expired")
}

enum class PantrySortOrder(val label: String) {
    EXPIRY_SOONEST("Expiry"),
    NAME_ASC("Name"),
    CALORIES_DESC("Calories")
}

data class PantryFilterRequest(
    val query: String = "",
    val category: FoodCategory? = null,
    val expiryFilter: PantryExpiryFilter = PantryExpiryFilter.ALL,
    val nonce: Long = System.currentTimeMillis()
)

data class PantryUiState(
    val items: List<FoodItem> = emptyList(),
    val searchQuery: String = "",
    val expiryFilter: PantryExpiryFilter = PantryExpiryFilter.ALL,
    val selectedCategory: FoodCategory? = null,
    val sortOrder: PantrySortOrder = PantrySortOrder.EXPIRY_SOONEST,
    val settings: HouseholdSettings = HouseholdSettings(),
    val totalCalories: Long = 0L,
    val catalogEntries: List<EmergencyFoodEntry> = emptyList()
)

class PantryViewModel(
    private val repository: FoodPrepRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val expiryFilter = MutableStateFlow(PantryExpiryFilter.ALL)
    private val selectedCategory = MutableStateFlow<FoodCategory?>(null)
    private val sortOrder = MutableStateFlow(PantrySortOrder.EXPIRY_SOONEST)

    val uiState: StateFlow<PantryUiState> = combine(
        repository.observeFoodItems(),
        settingsRepository.observeSettings(),
        searchQuery,
        expiryFilter,
        combine(
            selectedCategory,
            sortOrder,
            repository.observeEmergencyCatalog()
        ) { cat, sort, catalog -> Triple(cat, sort, catalog) }
    ) { allItems, settings, query, expFilter, (category, sort, catalog) ->
        val today = LocalDate.now()
        val trimmed = query.trim().lowercase()

        val filtered = allItems.filter { item ->
            val matchesQuery = trimmed.isEmpty() ||
                item.name.lowercase().contains(trimmed) ||
                item.category.displayName.lowercase().contains(trimmed) ||
                item.storageLocation.displayName.lowercase().contains(trimmed) ||
                item.notes.lowercase().contains(trimmed) ||
                item.lotOrBarcode.lowercase().contains(trimmed)

            val status = item.expiryStatus(today, settings.expiryWarningDays)
            val matchesExpiry = when (expFilter) {
                PantryExpiryFilter.ALL -> true
                PantryExpiryFilter.FAVORITES -> item.isFavorite
                PantryExpiryFilter.EXPIRING -> status == ExpiryStatus.URGENT || status == ExpiryStatus.EXPIRED
                PantryExpiryFilter.EXPIRED -> status == ExpiryStatus.EXPIRED
            }

            val matchesCategory = category == null || item.category == category
            matchesQuery && matchesExpiry && matchesCategory
        }

        val sorted = when (sort) {
            PantrySortOrder.EXPIRY_SOONEST -> filtered.sortedBy { it.expiryDateEpochDay }
            PantrySortOrder.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
            PantrySortOrder.CALORIES_DESC -> filtered.sortedByDescending { it.totalCalories }
        }

        PantryUiState(
            items = sorted,
            searchQuery = query,
            expiryFilter = expFilter,
            selectedCategory = category,
            sortOrder = sort,
            settings = settings,
            totalCalories = sorted.sumOf { it.totalCalories },
            catalogEntries = catalog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PantryUiState()
    )

    fun applyFilterRequest(request: PantryFilterRequest) {
        searchQuery.value = request.query
        selectedCategory.value = request.category
        expiryFilter.value = request.expiryFilter
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onExpiryFilterChange(filter: PantryExpiryFilter) {
        expiryFilter.value = filter
    }

    fun onCategorySelected(category: FoodCategory?) {
        selectedCategory.value = category
    }

    fun onSortOrderChange(order: PantrySortOrder) {
        sortOrder.value = order
    }

    fun saveItem(item: FoodItem) {
        viewModelScope.launch {
            repository.upsertFoodItem(item)
        }
    }

    fun adjustQuantity(id: Long, delta: Double) {
        viewModelScope.launch {
            repository.adjustFoodQuantity(id, delta)
        }
    }

    fun toggleFavorite(item: FoodItem) {
        viewModelScope.launch {
            repository.setFoodFavorite(item.id, !item.isFavorite)
        }
    }

    fun deleteItem(id: Long) {
        viewModelScope.launch {
            repository.deleteFoodItem(id)
        }
    }

    fun matchCatalogId(item: FoodItem): String? =
        uiState.value.catalogEntries.findBestMatchFor(item)?.id

    companion object {
        fun factory(
            repository: FoodPrepRepository,
            settingsRepository: SettingsRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PantryViewModel(repository, settingsRepository) as T
            }
        }
    }
}
