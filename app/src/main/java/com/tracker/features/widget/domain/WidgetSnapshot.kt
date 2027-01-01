package com.tracker.features.widget.domain

import com.tracker.features.settings.domain.AppSettings
import java.time.LocalDate

data class WidgetGrocerySummary(
    val totalCount: Int,
    val remainingCount: Int
)

data class WidgetUpcomingBirthday(
    val id: String,
    val name: String,
    val subtitle: String,
    val isToday: Boolean
)

data class WidgetUpcomingItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val isOverdue: Boolean
)

data class WidgetDailyItem(
    val id: String,
    val title: String,
    val isCompletedToday: Boolean
)

data class WidgetMilestoneItem(
    val id: String,
    val title: String,
    val label: String,
    val fraction: Float
)

data class WidgetSnapshot(
    val today: LocalDate,
    val upcomingTasks: List<WidgetUpcomingItem>,
    val dailyTasks: List<WidgetDailyItem>,
    val milestones: List<WidgetMilestoneItem>,
    val grocerySummary: WidgetGrocerySummary? = null,
    val upcomingBirthdays: List<WidgetUpcomingBirthday> = emptyList(),
    val settings: AppSettings = AppSettings()
)
