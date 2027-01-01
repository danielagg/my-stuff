package com.tracker.features.birthdays

import com.tracker.features.birthdays.domain.Birthday
import com.tracker.features.birthdays.notifications.BirthdayReminderCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class BirthdayReminderCalculatorTest {

    private val calculator = BirthdayReminderCalculator()
    private val zone = ZoneId.of("UTC")

    @Test
    fun `schedules 7d 1d and on-the-day reminders at 09_00 with age formatting`() {
        val birthday = Birthday(
            id = "alex",
            name = "Alex",
            month = 6,
            day = 15,
            birthYear = 1997
        )

        val reminders = calculator.calculate(
            birthdays = listOf(birthday),
            now = LocalDateTime.of(2027, 6, 1, 8, 0),
            zoneId = zone,
            reminderHour = 9
        )

        assertEquals(3, reminders.size)

        val sevenDay = reminders[0]
        assertEquals("bday_7d_alex_2027", sevenDay.id)
        assertEquals("Alex's birthday in 1 week", sevenDay.title)
        assertEquals("15 Jun · Turns 30", sevenDay.body)
        assertEquals(epochMillis(2027, 6, 8, 9, 0), sevenDay.triggerAtMillis)

        val oneDay = reminders[1]
        assertEquals("bday_1d_alex_2027", oneDay.id)
        assertEquals("Alex's birthday is tomorrow", oneDay.title)
        assertEquals("15 Jun · Turns 30", oneDay.body)
        assertEquals(epochMillis(2027, 6, 14, 9, 0), oneDay.triggerAtMillis)

        val onDay = reminders[2]
        assertEquals("bday_0d_alex_2027", onDay.id)
        assertEquals("Happy Birthday, Alex!", onDay.title)
        assertEquals("Today · 15 Jun · Turns 30", onDay.body)
        assertEquals(epochMillis(2027, 6, 15, 9, 0), onDay.triggerAtMillis)
    }

    @Test
    fun `omits age suffix when birthYear is null`() {
        val birthday = Birthday(
            id = "sam",
            name = "Sam",
            month = 9,
            day = 10,
            birthYear = null
        )

        val reminders = calculator.calculate(
            birthdays = listOf(birthday),
            now = LocalDateTime.of(2027, 9, 1, 8, 0),
            zoneId = zone
        )

        assertEquals(3, reminders.size)
        assertEquals("10 Sep", reminders[0].body)
        assertEquals("10 Sep", reminders[1].body)
        assertEquals("Today · 10 Sep", reminders[2].body)
    }

    @Test
    fun `rolls only past offsets to next year when birthday is 3 days away`() {
        val birthday = Birthday(
            id = "maya",
            name = "Maya",
            month = 6,
            day = 15,
            birthYear = 2000
        )

        val reminders = calculator.calculate(
            birthdays = listOf(birthday),
            now = LocalDateTime.of(2027, 6, 12, 10, 0),
            zoneId = zone,
            reminderHour = 9
        )

        assertEquals(3, reminders.size)

        // Sorted chronologically: 1d (2027), 0d (2027), then 7d (rolled to 2028)
        assertEquals("bday_1d_maya_2027", reminders[0].id)
        assertEquals(epochMillis(2027, 6, 14, 9, 0), reminders[0].triggerAtMillis)
        assertEquals("15 Jun · Turns 27", reminders[0].body)

        assertEquals("bday_0d_maya_2027", reminders[1].id)
        assertEquals(epochMillis(2027, 6, 15, 9, 0), reminders[1].triggerAtMillis)
        assertEquals("Today · 15 Jun · Turns 27", reminders[1].body)

        assertEquals("bday_7d_maya_2028", reminders[2].id)
        assertEquals(epochMillis(2028, 6, 8, 9, 0), reminders[2].triggerAtMillis)
        assertEquals("15 Jun · Turns 28", reminders[2].body)
    }

    @Test
    fun `handles Feb 29 leap-day birthday in non-leap year and rolls cleanly to leap year`() {
        val birthday = Birthday(
            id = "leap",
            name = "Leo",
            month = 2,
            day = 29,
            birthYear = 2000
        )

        // Before Feb 28 in non-leap year 2027 -> observed on Feb 28, 2027
        val beforeReminders = calculator.calculate(
            birthdays = listOf(birthday),
            now = LocalDateTime.of(2027, 2, 1, 8, 0),
            zoneId = zone
        )

        assertEquals(3, beforeReminders.size)
        assertEquals("bday_7d_leap_2027", beforeReminders[0].id)
        assertEquals(epochMillis(2027, 2, 21, 9, 0), beforeReminders[0].triggerAtMillis)
        assertEquals("28 Feb · Turns 27", beforeReminders[0].body)

        assertEquals("bday_1d_leap_2027", beforeReminders[1].id)
        assertEquals(epochMillis(2027, 2, 27, 9, 0), beforeReminders[1].triggerAtMillis)

        assertEquals("bday_0d_leap_2027", beforeReminders[2].id)
        assertEquals(epochMillis(2027, 2, 28, 9, 0), beforeReminders[2].triggerAtMillis)
        assertEquals("Today · 28 Feb · Turns 27", beforeReminders[2].body)

        // On Feb 28, 2027 at 09:00 -> all 3 roll to leap year 2028 (Feb 29!)
        val afterReminders = calculator.calculate(
            birthdays = listOf(birthday),
            now = LocalDateTime.of(2027, 2, 28, 9, 0),
            zoneId = zone
        )

        assertEquals(3, afterReminders.size)
        assertEquals("bday_7d_leap_2028", afterReminders[0].id)
        assertEquals(epochMillis(2028, 2, 22, 9, 0), afterReminders[0].triggerAtMillis)
        assertEquals("29 Feb · Turns 28", afterReminders[0].body)

        assertEquals("bday_1d_leap_2028", afterReminders[1].id)
        assertEquals(epochMillis(2028, 2, 28, 9, 0), afterReminders[1].triggerAtMillis)

        assertEquals("bday_0d_leap_2028", afterReminders[2].id)
        assertEquals(epochMillis(2028, 2, 29, 9, 0), afterReminders[2].triggerAtMillis)
        assertEquals("Today · 29 Feb · Turns 28", afterReminders[2].body)
    }

    private fun epochMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        LocalDateTime.of(year, month, day, hour, minute)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
}
