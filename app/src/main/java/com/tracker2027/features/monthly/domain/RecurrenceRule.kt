package com.tracker2027.features.monthly.domain

sealed interface RecurrenceRule {
    data object None : RecurrenceRule
    data class Monthly(val seriesId: String, val dayOfMonth: Int? = null) : RecurrenceRule
}
