package com.tracker2027.features.monthly

import com.tracker2027.features.monthly.domain.Deadline
import com.tracker2027.features.monthly.domain.MonthlyTask
import com.tracker2027.features.monthly.domain.ReminderPolicy
import com.tracker2027.features.monthly.notifications.MonthlyReminderCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

class MonthlyReminderCalculatorTest {

    private val calculator = MonthlyReminderCalculator()
    private val zone = ZoneId.of("UTC")

    @Test
    fun `skips completed tasks and ReminderPolicy Off`() {
        val tasks = listOf(
            MonthlyTask(
                id = "t1",
                title = "Completed bill",
                month = YearMonth.of(2027, 3),
                deadline = Deadline.Exact(LocalDate.of(2027, 3, 20)),
                isCompleted = true,
                reminderPolicy = ReminderPolicy.DaysBefore(7)
            ),
            MonthlyTask(
                id = "t2",
                title = "Muted task",
                month = YearMonth.of(2027, 3),
                deadline = Deadline.Vague,
                isCompleted = false,
                reminderPolicy = ReminderPolicy.Off
            )
        )

        val reminders = calculator.calculate(
            tasks = tasks,
            now = LocalDateTime.of(2027, 3, 1, 8, 0),
            zoneId = zone
        )

        assertTrue(reminders.isEmpty())
    }

    @Test
    fun `calculates exact deadline DaysBefore reminder when in future`() {
        val dueDate = LocalDate.of(2027, 3, 15)
        val task = MonthlyTask(
            id = "rent",
            title = "Pay rent",
            month = YearMonth.of(2027, 3),
            deadline = Deadline.Exact(dueDate),
            reminderPolicy = ReminderPolicy.DaysBefore(7)
        )

        val reminders = calculator.calculate(
            tasks = listOf(task),
            now = LocalDateTime.of(2027, 3, 1, 8, 0),
            zoneId = zone,
            reminderHour = 9
        )

        assertEquals(1, reminders.size)
        val reminder = reminders.single()
        assertEquals("exact_rent", reminder.id)
        assertEquals("Pay rent", reminder.title)
        assertEquals("Due 15 Mar", reminder.body)
        val expectedMillis = LocalDateTime.of(2027, 3, 8, 9, 0)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
        assertEquals(expectedMillis, reminder.triggerAtMillis)
    }

    @Test
    fun `skips exact deadline reminder when trigger time is not strictly after now`() {
        val task = MonthlyTask(
            id = "tax",
            title = "File taxes",
            month = YearMonth.of(2027, 3),
            deadline = Deadline.Exact(LocalDate.of(2027, 3, 15)),
            reminderPolicy = ReminderPolicy.DaysBefore(7)
        )

        val remindersAtExactTime = calculator.calculate(
            tasks = listOf(task),
            now = LocalDateTime.of(2027, 3, 8, 9, 0),
            zoneId = zone,
            reminderHour = 9
        )

        assertTrue(remindersAtExactTime.isEmpty())
    }

    @Test
    fun `calculates EveryMonday reminders only for future Mondays in task month`() {
        val task = MonthlyTask(
            id = "dentist",
            title = "Book dentist",
            month = YearMonth.of(2027, 3), // Mondays in Mar 2027: 1, 8, 15, 22, 29
            deadline = Deadline.Vague,
            reminderPolicy = ReminderPolicy.EveryMonday
        )

        val reminders = calculator.calculate(
            tasks = listOf(task),
            now = LocalDateTime.of(2027, 3, 8, 9, 0), // Mar 1 and Mar 8 at 09:00 excluded
            zoneId = zone,
            reminderHour = 9
        )

        assertEquals(3, reminders.size)
        assertEquals(
            listOf(
                "mon_dentist_2027-03-15",
                "mon_dentist_2027-03-22",
                "mon_dentist_2027-03-29"
            ),
            reminders.map { it.id }
        )
        assertTrue(reminders.all { it.title == "Book dentist" })
        assertTrue(reminders.all { it.body == "March reminder" })
    }
}
