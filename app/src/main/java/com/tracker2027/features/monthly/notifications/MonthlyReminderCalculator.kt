package com.tracker2027.features.monthly.notifications

import com.tracker2027.core.notifications.ScheduledReminder
import com.tracker2027.core.time.MondayWeekCalendar
import com.tracker2027.features.monthly.domain.Deadline
import com.tracker2027.features.monthly.domain.MonthlyTask
import com.tracker2027.features.monthly.domain.ReminderPolicy
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

class MonthlyReminderCalculator {

    fun calculate(
        tasks: List<MonthlyTask>,
        now: LocalDateTime,
        zoneId: ZoneId,
        reminderHour: Int = 9
    ): List<ScheduledReminder> {
        val reminders = mutableListOf<ScheduledReminder>()

        for (task in tasks) {
            if (task.isCompleted) continue

            when (val policy = task.reminderPolicy) {
                ReminderPolicy.Off -> Unit

                is ReminderPolicy.DaysBefore -> {
                    val exact = task.deadline as? Deadline.Exact ?: continue
                    val triggerAt = exact.date
                        .minusDays(policy.days.toLong())
                        .atTime(reminderHour, 0)
                    if (triggerAt.isAfter(now)) {
                        reminders.add(
                            ScheduledReminder(
                                id = "exact_${task.id}",
                                title = task.title,
                                body = "Due ${MondayWeekCalendar.formatShortDate(exact.date)}",
                                triggerAtMillis = triggerAt.atZone(zoneId).toInstant().toEpochMilli()
                            )
                        )
                    }
                }

                ReminderPolicy.EveryMonday -> {
                    val monthDisplayName = task.month.month.getDisplayName(
                        TextStyle.FULL,
                        Locale.ENGLISH
                    )
                    val mondays = MondayWeekCalendar.mondaysInMonth(task.month)
                    for (monday in mondays) {
                        val triggerAt = monday.atTime(reminderHour, 0)
                        if (triggerAt.isAfter(now)) {
                            reminders.add(
                                ScheduledReminder(
                                    id = "mon_${task.id}_$monday",
                                    title = task.title,
                                    body = "$monthDisplayName reminder",
                                    triggerAtMillis = triggerAt.atZone(zoneId).toInstant().toEpochMilli()
                                )
                            )
                        }
                    }
                }
            }
        }

        return reminders.sortedBy { it.triggerAtMillis }
    }
}
