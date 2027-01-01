package com.tracker2027.features.daily.ui

import com.tracker2027.features.daily.domain.DailyTask
import java.time.LocalDate

data class DailyTaskItemUi(
    val id: String,
    val title: String,
    val isCompleted: Boolean
)

data class DailyUiState(
    val today: LocalDate,
    val tasks: List<DailyTaskItemUi> = emptyList()
) {
    val completedCount: Int get() = tasks.count { it.isCompleted }
    val totalCount: Int get() = tasks.size
}

internal fun DailyTask.toUi(today: LocalDate): DailyTaskItemUi = DailyTaskItemUi(
    id = id,
    title = title,
    isCompleted = isCompletedOn(today)
)
