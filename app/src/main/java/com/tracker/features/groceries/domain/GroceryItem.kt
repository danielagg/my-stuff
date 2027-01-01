package com.tracker.features.groceries.domain

import java.time.LocalDate

data class GroceryItem(
    val id: String,
    val name: String,
    val checkedOnDate: LocalDate? = null,
    val createdAtMillis: Long = 0L,
    val sortOrder: Int = 0
) {
    fun isCheckedOn(date: LocalDate): Boolean = checkedOnDate == date
    fun isActiveOn(date: LocalDate): Boolean = checkedOnDate == null || checkedOnDate == date
}
