package com.tracker.features.groceries.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracker.core.time.Clock
import com.tracker.features.groceries.domain.GroceryRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GroceriesViewModel(
    private val repository: GroceryRepository,
    private val clock: Clock
) : ViewModel() {

    private val todayFlow = MutableStateFlow(clock.today())

    val uiState: StateFlow<GroceriesUiState> = combine(
        repository.observeItems(),
        todayFlow
    ) { items, today ->
        GroceriesUiState(
            today = today,
            items = items
                .filter { it.isActiveOn(today) }
                .map { it.toUi(today) }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GroceriesUiState(today = clock.today())
    )

    fun refreshDate() {
        val currentDate = clock.today()
        if (todayFlow.value != currentDate) {
            todayFlow.value = currentDate
        }
    }

    fun addItem(name: String) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.addItem(cleaned)
        }
    }

    fun toggleItem(id: String) {
        val today = clock.today()
        todayFlow.value = today
        viewModelScope.launch {
            repository.toggleItem(id, today)
        }
    }

    fun deleteItem(id: String) {
        viewModelScope.launch {
            repository.deleteItem(id)
        }
    }

    fun reorder(orderedIds: List<String>) {
        viewModelScope.launch {
            repository.reorder(orderedIds)
        }
    }

    fun completeRun() {
        viewModelScope.launch {
            withContext(NonCancellable) {
                repository.clearAll()
            }
        }
    }
}
