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
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object BackupSerializer {
    const val CURRENT_SCHEMA_VERSION = 1
    const val BACKUP_FILE_NAME = "my-stuff-backup.json"

    private val prettyJson = Json {
        prettyPrint = true
    }

    fun encode(snapshot: BackupSnapshot, exportedAtIso: String): String {
        val root = buildJsonObject {
            put("schemaVersion", CURRENT_SCHEMA_VERSION)
            put("exportedAtIso", exportedAtIso)
            put("dailyTasks", encodeDailyTasks(snapshot.dailyTasks))
            put("monthlyTasks", encodeMonthlyTasks(snapshot.monthlyTasks))
            put("milestones", encodeMilestones(snapshot.milestones))
            put("groceries", encodeGroceries(snapshot.groceries))
            put("birthdays", encodeBirthdays(snapshot.birthdays))
            snapshot.appearance?.let { put("settings", encodeAppearance(it)) }
        }
        return prettyJson.encodeToString(JsonObject.serializer(), root)
    }

    private fun encodeDailyTasks(tasks: List<DailyTask>): JsonArray = buildJsonArray {
        tasks.forEach { task ->
            add(buildJsonObject {
                put("id", task.id)
                put("title", task.title)
                put("sortOrder", task.sortOrder)
                task.completedOnDate?.let { put("completedOnDate", it.toString()) }
            })
        }
    }

    private fun encodeMonthlyTasks(tasks: List<MonthlyTask>): JsonArray = buildJsonArray {
        tasks.forEach { task ->
            add(buildJsonObject {
                put("id", task.id)
                put("title", task.title)
                put("month", task.month.toString())
                put("deadline", encodeDeadline(task.deadline))
                put("sortOrder", task.sortOrder)
                put("isCompleted", task.isCompleted)
                put("recurrence", encodeRecurrence(task.recurrence))
                put("reminderPolicy", encodeReminderPolicy(task.reminderPolicy))
            })
        }
    }

    private fun encodeDeadline(deadline: Deadline): JsonObject = buildJsonObject {
        when (deadline) {
            Deadline.Vague -> put("type", "vague")
            is Deadline.Exact -> {
                put("type", "exact")
                put("date", deadline.date.toString())
            }
        }
    }

    private fun encodeRecurrence(recurrence: RecurrenceRule): JsonObject = buildJsonObject {
        when (recurrence) {
            RecurrenceRule.None -> put("type", "none")
            is RecurrenceRule.Monthly -> {
                put("type", "monthly")
                put("seriesId", recurrence.seriesId)
                recurrence.dayOfMonth?.let { put("dayOfMonth", it) }
            }
        }
    }

    private fun encodeReminderPolicy(policy: ReminderPolicy): JsonObject = buildJsonObject {
        when (policy) {
            ReminderPolicy.Off -> put("type", "off")
            is ReminderPolicy.DaysBefore -> {
                put("type", "daysBefore")
                put("days", policy.days)
            }
            ReminderPolicy.EveryMonday -> put("type", "everyMonday")
        }
    }

    private fun encodeMilestones(milestones: List<Milestone>): JsonArray = buildJsonArray {
        milestones.forEach { milestone ->
            add(buildJsonObject {
                put("id", milestone.id)
                put("title", milestone.title)
                put("targetLabel", milestone.targetLabel)
                put("sortOrder", milestone.sortOrder)
                put("progress", encodeProgress(milestone.progress))
            })
        }
    }

    private fun encodeProgress(progress: MilestoneProgress): JsonObject = buildJsonObject {
        when (progress) {
            is MilestoneProgress.Count -> {
                put("type", "count")
                put("current", progress.current)
                put("target", progress.target)
                put("unit", progress.unit)
            }
            is MilestoneProgress.Percent -> {
                put("type", "percent")
                put("value", progress.value)
            }
        }
    }

    private fun encodeGroceries(items: List<GroceryItem>): JsonArray = buildJsonArray {
        items.forEach { item ->
            add(buildJsonObject {
                put("id", item.id)
                put("name", item.name)
                item.checkedOnDate?.let { put("checkedOnDate", it.toString()) }
                put("createdAtMillis", item.createdAtMillis)
                put("sortOrder", item.sortOrder)
            })
        }
    }

    private fun encodeBirthdays(birthdays: List<Birthday>): JsonArray = buildJsonArray {
        birthdays.forEach { birthday ->
            add(buildJsonObject {
                put("id", birthday.id)
                put("name", birthday.name)
                put("month", birthday.month)
                put("day", birthday.day)
                birthday.birthYear?.let { put("birthYear", JsonPrimitive(it)) }
            })
        }
    }

    private fun encodeAppearance(appearance: BackupAppearance): JsonObject = buildJsonObject {
        put("accentColor", appearance.accentColor.name)
        put("widgetTransparencyPercent", appearance.widgetTransparencyPercent.coerceIn(0, 100))
        put("widgetGlassEffect", appearance.widgetGlassEffect)
    }
}
