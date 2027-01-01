package com.tracker2027.features.monthly.data

import com.tracker2027.features.monthly.domain.Deadline
import com.tracker2027.features.monthly.domain.MonthlyTask
import com.tracker2027.features.monthly.domain.RecurrenceRule
import com.tracker2027.features.monthly.domain.ReminderPolicy
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.YearMonth

@Serializable
data class MonthlyStoreDto(
    val tasks: List<MonthlyTaskDto> = emptyList()
)

@Serializable
data class MonthlyTaskDto(
    val id: String,
    val title: String,
    val month: String,
    val deadlineType: String = DEADLINE_VAGUE,
    val deadlineDate: String? = null,
    val sortOrder: Int = 0,
    val isCompleted: Boolean = false,
    val recurrenceSeriesId: String? = null,
    val recurrenceDayOfMonth: Int? = null,
    val reminderType: String = REMINDER_EVERY_MONDAY,
    val reminderDaysBefore: Int? = null
) {
    fun toDomain(): MonthlyTask {
        val parsedMonth = YearMonth.parse(month)
        val parsedDeadline = when (deadlineType) {
            DEADLINE_EXACT -> deadlineDate?.let { Deadline.Exact(LocalDate.parse(it)) } ?: Deadline.Vague
            else -> Deadline.Vague
        }
        val parsedRecurrence = if (recurrenceSeriesId != null) {
            RecurrenceRule.Monthly(
                seriesId = recurrenceSeriesId,
                dayOfMonth = recurrenceDayOfMonth
            )
        } else {
            RecurrenceRule.None
        }
        val parsedReminder = when (reminderType) {
            REMINDER_OFF -> ReminderPolicy.Off
            REMINDER_DAYS_BEFORE -> ReminderPolicy.DaysBefore(reminderDaysBefore ?: 7)
            else -> ReminderPolicy.EveryMonday
        }
        return MonthlyTask(
            id = id,
            title = title,
            month = parsedMonth,
            deadline = parsedDeadline,
            sortOrder = sortOrder,
            isCompleted = isCompleted,
            recurrence = parsedRecurrence,
            reminderPolicy = parsedReminder
        )
    }

    companion object {
        const val DEADLINE_VAGUE = "VAGUE"
        const val DEADLINE_EXACT = "EXACT"
        const val REMINDER_OFF = "OFF"
        const val REMINDER_DAYS_BEFORE = "DAYS_BEFORE"
        const val REMINDER_EVERY_MONDAY = "EVERY_MONDAY"

        fun fromDomain(task: MonthlyTask): MonthlyTaskDto {
            val (deadlineType, deadlineDate) = when (val d = task.deadline) {
                Deadline.Vague -> DEADLINE_VAGUE to null
                is Deadline.Exact -> DEADLINE_EXACT to d.date.toString()
            }
            val (seriesId, dayOfMonth) = when (val r = task.recurrence) {
                RecurrenceRule.None -> null to null
                is RecurrenceRule.Monthly -> r.seriesId to r.dayOfMonth
            }
            val (reminderType, reminderDays) = when (val p = task.reminderPolicy) {
                ReminderPolicy.Off -> REMINDER_OFF to null
                is ReminderPolicy.DaysBefore -> REMINDER_DAYS_BEFORE to p.days
                ReminderPolicy.EveryMonday -> REMINDER_EVERY_MONDAY to null
            }
            return MonthlyTaskDto(
                id = task.id,
                title = task.title,
                month = task.month.toString(),
                deadlineType = deadlineType,
                deadlineDate = deadlineDate,
                sortOrder = task.sortOrder,
                isCompleted = task.isCompleted,
                recurrenceSeriesId = seriesId,
                recurrenceDayOfMonth = dayOfMonth,
                reminderType = reminderType,
                reminderDaysBefore = reminderDays
            )
        }
    }
}
