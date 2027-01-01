package com.tracker.features.widget.domain

import com.tracker.core.time.MondayWeekCalendar
import com.tracker.features.daily.domain.DailyTask
import com.tracker.features.groceries.domain.GroceryItem
import com.tracker.features.milestones.domain.Milestone
import com.tracker.features.monthly.domain.Deadline
import com.tracker.features.monthly.domain.MonthlyTask
import com.tracker.features.settings.domain.AppSettings
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

object WidgetSnapshotBuilder {

    fun build(
        today: LocalDate,
        dailyTasks: List<DailyTask>,
        monthlyTasks: List<MonthlyTask>,
        milestones: List<Milestone>,
        groceryItems: List<GroceryItem> = emptyList(),
        settings: AppSettings = AppSettings(),
        maxUpcoming: Int = 5,
        maxDaily: Int = 8,
        maxMilestones: Int = 4
    ): WidgetSnapshot {
        return WidgetSnapshot(
            today = today,
            upcomingTasks = selectUpcomingTasks(today, monthlyTasks, maxUpcoming),
            dailyTasks = selectDailyTasks(today, dailyTasks, maxDaily),
            milestones = selectMilestones(milestones, maxMilestones),
            grocerySummary = buildGrocerySummary(today, groceryItems),
            settings = settings
        )
    }

    private fun buildGrocerySummary(
        today: LocalDate,
        groceryItems: List<GroceryItem>
    ): WidgetGrocerySummary? {
        val active = groceryItems.filter { it.isActiveOn(today) }
        if (active.isEmpty()) return null
        val remaining = active.count { !it.isCheckedOn(today) }
        return WidgetGrocerySummary(totalCount = active.size, remainingCount = remaining)
    }

    private fun selectUpcomingTasks(
        today: LocalDate,
        monthlyTasks: List<MonthlyTask>,
        maxUpcoming: Int
    ): List<WidgetUpcomingItem> {
        if (maxUpcoming <= 0) return emptyList()

        val currentMonth = YearMonth.from(today)
        val incomplete = monthlyTasks.filterNot { it.isCompleted }

        val (overdueTasks, nonOverdueTasks) = incomplete.partition { task ->
            isOverdue(task, today, currentMonth)
        }

        val bucket1 = overdueTasks
            .sortedWith(compareBy<MonthlyTask> { it.month }.thenBy { it.sortOrder })
            .map { it.toWidgetUpcomingItem(isOverdue = true) }

        val bucket2 = nonOverdueTasks
            .filter { it.month == currentMonth }
            .sortedBy { it.sortOrder }
            .map { it.toWidgetUpcomingItem(isOverdue = false) }

        val combined = bucket1 + bucket2
        if (combined.size >= maxUpcoming) {
            return combined.take(maxUpcoming)
        }

        val remaining = maxUpcoming - combined.size
        val bucket3 = nonOverdueTasks
            .filter { it.month > currentMonth }
            .sortedWith(compareBy<MonthlyTask> { it.month }.thenBy { it.sortOrder })
            .take(remaining)
            .map { it.toWidgetUpcomingItem(isOverdue = false) }

        return combined + bucket3
    }

    private fun isOverdue(
        task: MonthlyTask,
        today: LocalDate,
        currentMonth: YearMonth
    ): Boolean {
        if (task.month < currentMonth) return true
        return when (val deadline = task.deadline) {
            is Deadline.Exact -> deadline.date < today
            Deadline.Vague -> false
        }
    }

    private fun MonthlyTask.toWidgetUpcomingItem(isOverdue: Boolean): WidgetUpcomingItem {
        val baseLabel = when (val d = deadline) {
            is Deadline.Exact -> MondayWeekCalendar.formatShortDate(d.date)
            Deadline.Vague -> month.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
        }
        val subtitle = if (isOverdue) "$baseLabel · Overdue" else baseLabel
        return WidgetUpcomingItem(
            id = id,
            title = title,
            subtitle = subtitle,
            isOverdue = isOverdue
        )
    }

    private fun selectDailyTasks(
        today: LocalDate,
        dailyTasks: List<DailyTask>,
        maxDaily: Int
    ): List<WidgetDailyItem> {
        if (maxDaily <= 0) return emptyList()
        return dailyTasks
            .sortedBy { it.sortOrder }
            .take(maxDaily)
            .map { task ->
                WidgetDailyItem(
                    id = task.id,
                    title = task.title,
                    isCompletedToday = task.isCompletedOn(today)
                )
            }
    }

    private fun selectMilestones(
        milestones: List<Milestone>,
        maxMilestones: Int
    ): List<WidgetMilestoneItem> {
        if (maxMilestones <= 0) return emptyList()
        return milestones
            .sortedBy { it.sortOrder }
            .take(maxMilestones)
            .map { milestone ->
                WidgetMilestoneItem(
                    id = milestone.id,
                    title = milestone.title,
                    label = milestone.progress.displayLabel,
                    fraction = milestone.progress.fraction
                )
            }
    }
}
