package com.tracker.features.birthdays.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

data class Birthday(
    val id: String,
    val name: String,
    val month: Int, // 1..12
    val day: Int,   // 1..31
    val birthYear: Int? = null
) {
    fun dateInYear(year: Int): LocalDate {
        val ym = YearMonth.of(year, month)
        return ym.atDay(day.coerceAtMost(ym.lengthOfMonth()))
    }

    fun nextOccurrenceOnOrAfter(today: LocalDate): LocalDate {
        val thisYear = dateInYear(today.year)
        return if (!thisYear.isBefore(today)) thisYear else dateInYear(today.year + 1)
    }

    fun daysUntil(today: LocalDate): Long =
        ChronoUnit.DAYS.between(today, nextOccurrenceOnOrAfter(today))

    fun turningAgeOn(occurrenceDate: LocalDate): Int? =
        birthYear?.let { (occurrenceDate.year - it).takeIf { age -> age > 0 } }
}
