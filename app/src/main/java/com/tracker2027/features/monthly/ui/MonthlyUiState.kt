package com.tracker2027.features.monthly.ui

import com.tracker2027.features.monthly.domain.MonthlyTask
import java.time.YearMonth

data class MonthlyUiState(
    val selectedMonth: YearMonth,
    val tasksForMonth: List<MonthlyTask> = emptyList(),
    val monthsWithIncompleteTasks: Set<YearMonth> = emptySet(),
    val editingTask: MonthlyTask? = null,
    val isAddDialogOpen: Boolean = false
)
