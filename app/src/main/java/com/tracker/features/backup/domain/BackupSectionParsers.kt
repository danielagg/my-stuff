package com.tracker.features.backup.domain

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
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

internal object BackupSectionParsers {

    fun parseDailyTask(obj: JsonObject, index: Int): DailyTask? {
        val title = obj.requiredNonBlankString("title") ?: return null
        val completedDateResult = obj.optionalLocalDate("completedOnDate") ?: return null
        val id = obj.optionalNonBlankString("id") ?: UUID.randomUUID().toString()
        val sortOrder = obj.optionalInt("sortOrder") ?: index
        return DailyTask(
            id = id,
            title = title,
            sortOrder = sortOrder,
            completedOnDate = completedDateResult.value
        )
    }

    fun parseMonthlyTask(obj: JsonObject, index: Int): MonthlyTask? {
        val title = obj.requiredNonBlankString("title") ?: return null
        val monthStr = obj.requiredNonBlankString("month") ?: return null
        val month = runCatching { YearMonth.parse(monthStr) }.getOrNull() ?: return null
        val deadline = parseDeadline(obj["deadline"]) ?: return null
        val recurrence = parseRecurrence(obj["recurrence"]) ?: return null
        val reminderPolicy = parseReminderPolicy(obj["reminderPolicy"]) ?: return null
        val id = obj.optionalNonBlankString("id") ?: UUID.randomUUID().toString()
        val sortOrder = obj.optionalInt("sortOrder") ?: index
        val isCompleted = obj.optionalBoolean("isCompleted") ?: false

        return MonthlyTask(
            id = id,
            title = title,
            month = month,
            deadline = deadline,
            sortOrder = sortOrder,
            isCompleted = isCompleted,
            recurrence = recurrence,
            reminderPolicy = reminderPolicy
        )
    }

    fun parseMilestone(obj: JsonObject, index: Int): Milestone? {
        val title = obj.requiredNonBlankString("title") ?: return null
        val progress = parseProgress(obj["progress"]) ?: return null
        val id = obj.optionalNonBlankString("id") ?: UUID.randomUUID().toString()
        val targetLabel = obj.optionalString("targetLabel") ?: ""
        val sortOrder = obj.optionalInt("sortOrder") ?: index
        return Milestone(
            id = id,
            title = title,
            targetLabel = targetLabel,
            progress = progress,
            sortOrder = sortOrder
        )
    }

    fun parseGrocery(obj: JsonObject, index: Int): GroceryItem? {
        val name = obj.requiredNonBlankString("name") ?: return null
        val checkedDateResult = obj.optionalLocalDate("checkedOnDate") ?: return null
        val id = obj.optionalNonBlankString("id") ?: UUID.randomUUID().toString()
        val createdAtMillis = obj.optionalLong("createdAtMillis") ?: 0L
        val sortOrder = obj.optionalInt("sortOrder") ?: index
        return GroceryItem(
            id = id,
            name = name,
            checkedOnDate = checkedDateResult.value,
            createdAtMillis = createdAtMillis,
            sortOrder = sortOrder
        )
    }

    fun parseBirthday(obj: JsonObject, index: Int): Birthday? {
        val name = obj.requiredNonBlankString("name") ?: return null
        val month = obj.requiredInt("month") ?: return null
        val day = obj.requiredInt("day") ?: return null
        if (month !in 1..12) return null
        val maxDayForMonth = YearMonth.of(2024, month).lengthOfMonth()
        if (day !in 1..maxDayForMonth) return null

        val birthYearElement = obj["birthYear"]
        val birthYear = if (birthYearElement == null || birthYearElement is JsonNull) {
            null
        } else {
            val year = (birthYearElement as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull
                ?: return null
            if (year !in 1900..3000) return null
            year
        }

        val id = obj.optionalNonBlankString("id") ?: UUID.randomUUID().toString()
        return Birthday(id = id, name = name, month = month, day = day, birthYear = birthYear)
    }

    fun parseAppearance(obj: JsonObject, warnings: MutableList<String>): BackupAppearance {
        val rawAccent = obj.optionalNonBlankString("accentColor")
        val accent = if (rawAccent == null) {
            AccentColor.PEACH
        } else {
            AccentColor.entries.firstOrNull { it.name.equals(rawAccent, ignoreCase = true) }
                ?: run {
                    warnings += "Unknown accentColor '$rawAccent'; fell back to Peach."
                    AccentColor.PEACH
                }
        }
        val transparency = (obj.optionalInt("widgetTransparencyPercent") ?: 0).coerceIn(0, 100)
        val glass = obj.optionalBoolean("widgetGlassEffect") ?: false
        return BackupAppearance(accent, transparency, glass)
    }

    private fun parseDeadline(element: JsonElement?): Deadline? {
        if (element == null || element is JsonNull) return Deadline.Vague
        val obj = element as? JsonObject ?: return null
        return when (obj.requiredNonBlankString("type")) {
            "vague" -> Deadline.Vague
            "exact" -> {
                val dateStr = obj.requiredNonBlankString("date") ?: return null
                val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return null
                Deadline.Exact(date)
            }
            else -> null
        }
    }

    private fun parseRecurrence(element: JsonElement?): RecurrenceRule? {
        if (element == null || element is JsonNull) return RecurrenceRule.None
        val obj = element as? JsonObject ?: return null
        return when (obj.requiredNonBlankString("type")) {
            "none" -> RecurrenceRule.None
            "monthly" -> {
                val seriesId = obj.requiredNonBlankString("seriesId") ?: return null
                val dayElement = obj["dayOfMonth"]
                val dayOfMonth = if (dayElement == null || dayElement is JsonNull) {
                    null
                } else {
                    val d = (dayElement as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull ?: return null
                    if (d !in 1..31) return null
                    d
                }
                RecurrenceRule.Monthly(seriesId, dayOfMonth)
            }
            else -> null
        }
    }

    private fun parseReminderPolicy(element: JsonElement?): ReminderPolicy? {
        if (element == null || element is JsonNull) return ReminderPolicy.EveryMonday
        val obj = element as? JsonObject ?: return null
        return when (obj.requiredNonBlankString("type")) {
            "off" -> ReminderPolicy.Off
            "everyMonday" -> ReminderPolicy.EveryMonday
            "daysBefore" -> {
                val days = obj.requiredInt("days") ?: return null
                if (days < 0) return null
                ReminderPolicy.DaysBefore(days)
            }
            else -> null
        }
    }

    private fun parseProgress(element: JsonElement?): MilestoneProgress? {
        val obj = element as? JsonObject ?: return null
        return when (obj.requiredNonBlankString("type")) {
            "count" -> {
                val current = obj.requiredInt("current") ?: return null
                val target = obj.requiredInt("target") ?: return null
                if (current < 0 || target <= 0) return null
                val unit = obj.optionalString("unit") ?: ""
                MilestoneProgress.Count(current = current, target = target, unit = unit)
            }
            "percent" -> {
                val value = obj.requiredInt("value") ?: return null
                if (value !in 0..100) return null
                MilestoneProgress.Percent(value)
            }
            else -> null
        }
    }
}
