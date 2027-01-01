package com.tracker2027.features.monthly.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracker2027.core.time.Clock
import com.tracker2027.core.time.MondayWeekCalendar
import com.tracker2027.features.monthly.domain.Deadline
import com.tracker2027.features.monthly.domain.DeleteScope
import com.tracker2027.features.monthly.domain.MonthlyRepository
import com.tracker2027.features.monthly.domain.MonthlyTask
import com.tracker2027.features.monthly.domain.ReminderPolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

class MonthlyViewModel(
    private val repository: MonthlyRepository,
    clock: Clock
) : ViewModel() {

    private val initialMonth: YearMonth = run {
        val today = clock.today()
        if (today.year == MondayWeekCalendar.TARGET_YEAR) {
            YearMonth.of(MondayWeekCalendar.TARGET_YEAR, today.monthValue)
        } else {
            YearMonth.of(MondayWeekCalendar.TARGET_YEAR, 1)
        }
    }

    private val selectedMonth = MutableStateFlow(initialMonth)
    private val editingTask = MutableStateFlow<MonthlyTask?>(null)
    private val isAddDialogOpen = MutableStateFlow(false)

    val uiState: StateFlow<MonthlyUiState> = combine(
        selectedMonth,
        repository.observeAllTasks(),
        editingTask,
        isAddDialogOpen
    ) { month, allTasks, editing, addOpen ->
        val monthTasks = allTasks
            .filter { it.month == month }
            .sortedBy { it.sortOrder }
        val incompleteMonths = allTasks
            .asSequence()
            .filter { !it.isCompleted }
            .map { it.month }
            .toSet()

        MonthlyUiState(
            selectedMonth = month,
            tasksForMonth = monthTasks,
            monthsWithIncompleteTasks = incompleteMonths,
            editingTask = editing,
            isAddDialogOpen = addOpen
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MonthlyUiState(selectedMonth = initialMonth)
    )

    fun selectMonth(month: YearMonth) {
        selectedMonth.value = month
    }

    fun openAddDialog() {
        editingTask.value = null
        isAddDialogOpen.value = true
    }

    fun openEditDialog(task: MonthlyTask) {
        isAddDialogOpen.value = false
        editingTask.value = task
    }

    fun dismissDialog() {
        isAddDialogOpen.value = false
        editingTask.value = null
    }

    fun addTask(
        title: String,
        deadline: Deadline,
        repeatsMonthly: Boolean,
        reminderPolicy: ReminderPolicy
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val month = selectedMonth.value
        dismissDialog()
        viewModelScope.launch {
            repository.addTask(
                title = cleanTitle,
                month = month,
                deadline = deadline,
                repeatsMonthly = repeatsMonthly,
                reminderPolicy = reminderPolicy
            )
        }
    }

    fun updateTask(task: MonthlyTask) {
        val cleanTitle = task.title.trim()
        if (cleanTitle.isEmpty()) return
        dismissDialog()
        viewModelScope.launch {
            repository.updateTask(task.copy(title = cleanTitle))
        }
    }

    fun toggleCompletion(id: String) {
        viewModelScope.launch {
            repository.toggleCompletion(id)
        }
    }

    fun deleteTask(id: String, scope: DeleteScope = DeleteScope.SINGLE_MONTH) {
        dismissDialog()
        viewModelScope.launch {
            repository.deleteTask(id, scope)
        }
    }

    fun reorderTasks(orderedIds: List<String>) {
        val month = selectedMonth.value
        viewModelScope.launch {
            repository.reorderMonth(month, orderedIds)
        }
    }
}
