package com.tracker2027.features.monthly.domain

sealed interface ReminderPolicy {
    data object Off : ReminderPolicy
    data class DaysBefore(val days: Int = 7) : ReminderPolicy
    data object EveryMonday : ReminderPolicy
}
