package com.tracker.core.time

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object MondayWeekCalendar {
    val WEEK_START: DayOfWeek = DayOfWeek.MONDAY

    private val shortDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

    private val dayMonthHeaderFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)

    fun monthsInYear(year: Int): List<YearMonth> =
        Month.entries.map { YearMonth.of(year, it) }

    fun mondaysInMonth(yearMonth: YearMonth): List<LocalDate> {
        val firstMonday = yearMonth.atDay(1)
            .with(TemporalAdjusters.nextOrSame(WEEK_START))
        val endOfMonth = yearMonth.atEndOfMonth()
        val mondays = mutableListOf<LocalDate>()
        var current = firstMonday
        while (!current.isAfter(endOfMonth)) {
            mondays.add(current)
            current = current.plusWeeks(1)
        }
        return mondays
    }

    fun nextMondayOnOrAfter(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.nextOrSame(WEEK_START))

    fun formatShortDate(date: LocalDate): String = date.format(shortDateFormatter)

    fun formatTodayHeader(date: LocalDate): String = date.format(dayMonthHeaderFormatter)
}
