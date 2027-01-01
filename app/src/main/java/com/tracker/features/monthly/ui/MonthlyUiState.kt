package com.tracker.features.monthly.ui

import com.tracker.features.monthly.domain.MonthlyTask
import java.time.YearMonth

data class MonthlyUiState(
    val selectedMonth: YearMonth,
    val tasksForMonth: List<MonthlyTask> = emptyList(),
    val monthsWithIncompleteTasks: Set<YearMonth> = emptySet(),
    val editingTask: MonthlyTask? = null,
    val isAddDialogOpen: Boolean = false
)
