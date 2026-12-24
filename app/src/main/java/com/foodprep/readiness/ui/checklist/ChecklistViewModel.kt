package com.foodprep.readiness.ui.checklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.readiness.domain.model.ChecklistCategory
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChecklistUiState(
    val items: List<ReadinessChecklistItem> = emptyList(),
    val selectedCategory: ChecklistCategory? = null,
    val completedCount: Int = 0,
    val totalCount: Int = 0
)

class ChecklistViewModel(
    private val repository: FoodPrepRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<ChecklistCategory?>(null)

    val uiState: StateFlow<ChecklistUiState> = combine(
        repository.observeChecklistItems(),
        selectedCategory
    ) { allItems, category ->
        ChecklistUiState(
            items = if (category == null) allItems else allItems.filter { it.category == category },
            selectedCategory = category,
            completedCount = allItems.count { it.isCompleted },
            totalCount = allItems.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChecklistUiState()
    )

    fun selectCategory(category: ChecklistCategory?) {
        selectedCategory.value = category
    }

    fun toggleCompleted(item: ReadinessChecklistItem) {
        viewModelScope.launch {
            repository.setChecklistCompleted(item.id, !item.isCompleted)
        }
    }

    fun addCustomItem(title: String, description: String, category: ChecklistCategory) {
        viewModelScope.launch {
            repository.upsertChecklistItem(
                ReadinessChecklistItem(
                    title = title.trim(),
                    description = description.trim(),
                    category = category,
                    isCompleted = false,
                    isCustom = true,
                    priority = 2
                )
            )
        }
    }

    fun deleteItem(id: Long) {
        viewModelScope.launch {
            repository.deleteChecklistItem(id)
        }
    }

    fun resetCompletion() {
        viewModelScope.launch {
            repository.resetChecklistCompletion()
        }
    }

    companion object {
        fun factory(repository: FoodPrepRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ChecklistViewModel(repository) as T
                }
            }
    }
}
