package com.tracker2027.features.daily.domain

import java.time.LocalDate

data class DailyTask(
    val id: String,
    val title: String,
    val sortOrder: Int,
    val completedOnDate: LocalDate? = null
) {
    fun isCompletedOn(date: LocalDate): Boolean = completedOnDate == date
}
