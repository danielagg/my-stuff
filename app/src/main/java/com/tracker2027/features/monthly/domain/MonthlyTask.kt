package com.tracker2027.features.monthly.domain

import java.time.YearMonth

data class MonthlyTask(
    val id: String,
    val title: String,
    val month: YearMonth,
    val deadline: Deadline = Deadline.Vague,
    val sortOrder: Int = 0,
    val isCompleted: Boolean = false,
    val recurrence: RecurrenceRule = RecurrenceRule.None,
    val reminderPolicy: ReminderPolicy = ReminderPolicy.EveryMonday
)
