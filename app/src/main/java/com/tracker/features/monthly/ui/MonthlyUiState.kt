package com.tracker.features.monthly.ui

import com.tracker.features.monthly.domain.MonthlyTask
import java.time.YearMonth

data class MonthlyBirthdayItem(
    val id: String,
    val name: String,
    val dateLabel: String,
    val ageLabel: String?
)

data class MonthlyUiState(
    val selectedMonth: YearMonth,
    val tasksForMonth: List<MonthlyTask> = emptyList(),
    val birthdaysForMonth: List<MonthlyBirthdayItem> = emptyList(),
    val monthsWithIncompleteTasks: Set<YearMonth> = emptySet(),
    val editingTask: MonthlyTask? = null,
    val isAddDialogOpen: Boolean = false
)
