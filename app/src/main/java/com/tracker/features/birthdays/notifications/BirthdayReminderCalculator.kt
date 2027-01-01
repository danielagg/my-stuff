package com.tracker.features.birthdays.notifications

import com.tracker.core.notifications.ScheduledReminder
import com.tracker.core.time.MondayWeekCalendar
import com.tracker.features.birthdays.domain.Birthday
import java.time.LocalDateTime
import java.time.ZoneId

class BirthdayReminderCalculator {

    fun calculate(
        birthdays: List<Birthday>,
        now: LocalDateTime,
        zoneId: ZoneId,
        reminderHour: Int = 9
    ): List<ScheduledReminder> {
        val today = now.toLocalDate()
        val reminders = mutableListOf<ScheduledReminder>()

        for (birthday in birthdays) {
            for (daysBefore in REMINDER_OFFSETS_DAYS) {
                var occurrence = birthday.nextOccurrenceOnOrAfter(today)
                var triggerAt = occurrence.minusDays(daysBefore).atTime(reminderHour, 0)
                if (!triggerAt.isAfter(now)) {
                    occurrence = birthday.dateInYear(occurrence.year + 1)
                    triggerAt = occurrence.minusDays(daysBefore).atTime(reminderHour, 0)
                }

                val shortDate = MondayWeekCalendar.formatShortDate(occurrence)
                val ageSuffix = birthday.turningAgeOn(occurrence)
                    ?.let { " · Turns $it" }
                    .orEmpty()

                val (id, title, body) = when (daysBefore) {
                    7L -> Triple(
                        "bday_7d_${birthday.id}_${occurrence.year}",
                        "${birthday.name}'s birthday in 1 week",
                        "$shortDate$ageSuffix"
                    )
                    1L -> Triple(
                        "bday_1d_${birthday.id}_${occurrence.year}",
                        "${birthday.name}'s birthday is tomorrow",
                        "$shortDate$ageSuffix"
                    )
                    else -> Triple(
                        "bday_0d_${birthday.id}_${occurrence.year}",
                        "Happy Birthday, ${birthday.name}!",
                        "Today · $shortDate$ageSuffix"
                    )
                }

                reminders.add(
                    ScheduledReminder(
                        id = id,
                        title = title,
                        body = body,
                        triggerAtMillis = triggerAt.atZone(zoneId).toInstant().toEpochMilli()
                    )
                )
            }
        }

        return reminders.sortedBy { it.triggerAtMillis }
    }

    companion object {
        private val REMINDER_OFFSETS_DAYS = listOf(7L, 1L, 0L)
    }
}
