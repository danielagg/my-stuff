package com.tracker2027.core.time

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class MondayWeekCalendarTest {

    @Test
    fun `year2027Months returns all 12 months of 2027 in order`() {
        val months = MondayWeekCalendar.year2027Months()
        assertEquals(12, months.size)
        assertEquals(YearMonth.of(2027, 1), months.first())
        assertEquals(YearMonth.of(2027, 12), months.last())
    }

    @Test
    fun `mondaysInMonth returns all Mondays in January 2027`() {
        val mondays = MondayWeekCalendar.mondaysInMonth(YearMonth.of(2027, 1))
        assertEquals(
            listOf(
                LocalDate.of(2027, 1, 4),
                LocalDate.of(2027, 1, 11),
                LocalDate.of(2027, 1, 18),
                LocalDate.of(2027, 1, 25)
            ),
            mondays
        )
        assertEquals(true, mondays.all { it.dayOfWeek == DayOfWeek.MONDAY })
    }

    @Test
    fun `nextMondayOnOrAfter returns same day when already Monday`() {
        val monday = LocalDate.of(2027, 3, 1)
        assertEquals(monday, MondayWeekCalendar.nextMondayOnOrAfter(monday))
        assertEquals(
            LocalDate.of(2027, 3, 8),
            MondayWeekCalendar.nextMondayOnOrAfter(LocalDate.of(2027, 3, 2))
        )
    }
}
