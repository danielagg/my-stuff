package com.tracker.features.birthdays.ui

import com.tracker.core.time.MondayWeekCalendar
import com.tracker.features.birthdays.domain.Birthday
import java.time.LocalDate

data class BirthdayItemUi(
    val birthday: Birthday,
    val nextDate: LocalDate,
    val daysUntil: Long,
    val dateLabel: String,
    val ageLabel: String?,
    val countdownLabel: String
)

data class BirthdaysUiState(
    val today: LocalDate,
    val items: List<BirthdayItemUi> = emptyList()
)

internal fun Birthday.toUi(today: LocalDate): BirthdayItemUi {
    val nextDate = nextOccurrenceOnOrAfter(today)
    val days = daysUntil(today)
    val countdown = when (days) {
        0L -> "Today"
        1L -> "Tomorrow"
        else -> "In $days days"
    }
    return BirthdayItemUi(
        birthday = this,
        nextDate = nextDate,
        daysUntil = days,
        dateLabel = MondayWeekCalendar.formatShortDate(nextDate),
        ageLabel = turningAgeOn(nextDate)?.let { "Turns $it" },
        countdownLabel = countdown
    )
}
