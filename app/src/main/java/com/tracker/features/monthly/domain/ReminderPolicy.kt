package com.tracker.features.monthly.domain

sealed interface ReminderPolicy {
    data object Off : ReminderPolicy
    data class DaysBefore(val days: Int = 7) : ReminderPolicy
    data object EveryMonday : ReminderPolicy
}
