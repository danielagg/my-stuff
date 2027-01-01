package com.tracker.features.groceries.ui

import com.tracker.features.groceries.domain.GroceryItem
import java.time.LocalDate

data class GroceryItemUi(
    val id: String,
    val name: String,
    val isChecked: Boolean
)

data class GroceriesUiState(
    val today: LocalDate,
    val items: List<GroceryItemUi> = emptyList()
) {
    val hasItems: Boolean get() = items.isNotEmpty()
    val remainingCount: Int get() = items.count { !it.isChecked }
    val checkedCount: Int get() = items.count { it.isChecked }
}

internal fun GroceryItem.toUi(today: LocalDate): GroceryItemUi = GroceryItemUi(
    id = id,
    name = name,
    isChecked = isCheckedOn(today)
)
