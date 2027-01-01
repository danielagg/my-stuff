package com.tracker2027.features.daily.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracker2027.core.time.Clock
import com.tracker2027.features.daily.domain.DailyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DailyViewModel(
    private val repository: DailyRepository,
    private val clock: Clock
) : ViewModel() {

    private val todayFlow = MutableStateFlow(clock.today())

    val uiState: StateFlow<DailyUiState> = combine(
        repository.observeTasks(),
        todayFlow
    ) { tasks, today ->
        DailyUiState(
            today = today,
            tasks = tasks.map { it.toUi(today) }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DailyUiState(today = clock.today())
    )

    fun refreshDate() {
        val currentDate = clock.today()
        if (todayFlow.value != currentDate) {
            todayFlow.value = currentDate
        }
    }

    fun addTask(title: String) {
        val cleaned = title.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.addTask(cleaned)
        }
    }

    fun updateTitle(id: String, title: String) {
        val cleaned = title.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.updateTitle(id, cleaned)
        }
    }

    fun toggleTask(id: String) {
        val today = clock.today()
        todayFlow.value = today
        viewModelScope.launch {
            repository.toggleCompletion(id, today)
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    fun reorder(orderedIds: List<String>) {
        viewModelScope.launch {
            repository.reorder(orderedIds)
        }
    }
}
