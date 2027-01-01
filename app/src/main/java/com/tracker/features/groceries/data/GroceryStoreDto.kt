package com.tracker.features.groceries.data

import com.tracker.features.groceries.domain.GroceryItem
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class GroceryStoreDto(
    val version: Int = 1,
    val items: List<GroceryItemDto> = emptyList()
)

@Serializable
data class GroceryItemDto(
    val id: String,
    val name: String,
    val checkedOnDate: String? = null,
    val createdAtMillis: Long = 0L,
    val sortOrder: Int? = null
)

internal fun GroceryItemDto.toDomain(fallbackOrder: Int): GroceryItem = GroceryItem(
    id = id,
    name = name,
    checkedOnDate = checkedOnDate?.let { raw ->
        runCatching { LocalDate.parse(raw) }.getOrNull()
    },
    createdAtMillis = createdAtMillis,
    sortOrder = sortOrder ?: fallbackOrder
)

internal fun GroceryItem.toDto(): GroceryItemDto = GroceryItemDto(
    id = id,
    name = name,
    checkedOnDate = checkedOnDate?.toString(),
    createdAtMillis = createdAtMillis,
    sortOrder = sortOrder
)
