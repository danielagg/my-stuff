package com.tracker.features.backup

import com.tracker.features.backup.domain.BackupAppearance
import com.tracker.features.backup.domain.BackupParseResult
import com.tracker.features.backup.domain.BackupParser
import com.tracker.features.backup.domain.BackupSerializer
import com.tracker.features.backup.domain.BackupSnapshot
import com.tracker.features.birthdays.domain.Birthday
import com.tracker.features.daily.domain.DailyTask
import com.tracker.features.groceries.domain.GroceryItem
import com.tracker.features.milestones.domain.Milestone
import com.tracker.features.milestones.domain.MilestoneProgress
import com.tracker.features.monthly.domain.Deadline
import com.tracker.features.monthly.domain.MonthlyTask
import com.tracker.features.monthly.domain.RecurrenceRule
import com.tracker.features.monthly.domain.ReminderPolicy
import com.tracker.features.settings.domain.AccentColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class BackupParserAndSerializerTest {

    @Test
    fun roundTrip_preservesAllSectionsCleanlyWithZeroWarnings() {
        val original = BackupSnapshot(
            dailyTasks = listOf(
                DailyTask("d1", "Change cat water", 0, LocalDate.of(2027, 1, 1))
            ),
            monthlyTasks = listOf(
                MonthlyTask(
                    id = "m1",
                    title = "Pay phone bill",
                    month = YearMonth.of(2027, 3),
                    deadline = Deadline.Exact(LocalDate.of(2027, 3, 15)),
                    sortOrder = 0,
                    isCompleted = false,
                    recurrence = RecurrenceRule.Monthly("series-1", 15),
                    reminderPolicy = ReminderPolicy.DaysBefore(7)
                )
            ),
            milestones = listOf(
                Milestone("ms1", "Read 12 books", "2027", MilestoneProgress.Count(4, 12, "books"), 0),
                Milestone("ms2", "Muscular", "", MilestoneProgress.Percent(45), 1)
            ),
            groceries = listOf(
                GroceryItem("g1", "Milk", null, 100L, 0)
            ),
            birthdays = listOf(
                Birthday("b1", "Mom", 4, 14, 1967)
            ),
            appearance = BackupAppearance(AccentColor.SAGE, 50, true)
        )

        val json = BackupSerializer.encode(original, "2027-01-01T18:00:00Z")
        val result = BackupParser.parse(json)

        assertTrue(result is BackupParseResult.Parsed)
        val parsed = result as BackupParseResult.Parsed
        assertEquals(0, parsed.droppedItemsCount)
        assertTrue(parsed.warnings.isEmpty())
        assertEquals(original, parsed.snapshot)
    }

    @Test
    fun legacyAndIncompatibleBackup_dropsBadItemsKeepsValidAndEmitsWarnings() {
        val legacyJson = """
            {
              "schemaVersion": 99,
              "legacyRemovedFeature": [{ "foo": "bar" }],
              "dailyTasks": [
                { "id": "d1", "title": "Valid daily", "sortOrder": 0 },
                { "id": "d2", "title": "   " },
                "not-an-object"
              ],
              "monthlyTasks": [
                { "id": "m1", "title": "Good bill", "month": "2027-05", "deadlineType": "vague" },
                { "id": "m2", "title": "Bad month", "month": "not-a-month" }
              ],
              "birthdays": [
                { "id": "b1", "name": "Alex", "month": 7, "day": 20 },
                { "id": "b2", "name": "Broken", "month": 15, "day": 99 }
              ],
              "settings": {
                "accentColor": "UNKNOWN_COLOR_2025",
                "widgetTransparencyPercent": 40,
                "widgetGlassEffect": true
              }
            }
        """.trimIndent()

        val result = BackupParser.parse(legacyJson)
        assertTrue(result is BackupParseResult.Parsed)
        val parsed = result as BackupParseResult.Parsed

        assertEquals(listOf("Valid daily"), parsed.snapshot.dailyTasks.map { it.title })
        assertEquals(listOf("Good bill"), parsed.snapshot.monthlyTasks.map { it.title })
        assertEquals(listOf("Alex"), parsed.snapshot.birthdays.map { it.name })
        assertEquals(AccentColor.PEACH, parsed.snapshot.appearance?.accentColor)
        assertEquals(4, parsed.droppedItemsCount)
        assertTrue(parsed.warnings.any { it.contains("legacyRemovedFeature") })
        assertTrue(parsed.warnings.any { it.contains("dailyTasks") })
        assertTrue(parsed.warnings.any { it.contains("monthlyTasks") })
        assertTrue(parsed.warnings.any { it.contains("birthdays") })
    }

    @Test
    fun corruptedOrUnrelatedJson_returnsInvalidFile() {
        assertTrue(BackupParser.parse("{ broken json") is BackupParseResult.InvalidFile)
        assertTrue(BackupParser.parse("""{"hello":"world"}""") is BackupParseResult.InvalidFile)
    }
}
