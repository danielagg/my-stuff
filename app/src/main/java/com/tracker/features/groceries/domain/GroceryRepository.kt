package com.tracker.features.groceries.domain

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface GroceryRepository {
    fun observeItems(): Flow<List<GroceryItem>>
    suspend fun getItems(): List<GroceryItem>
    suspend fun addItem(name: String): GroceryItem
    suspend fun toggleItem(id: String, date: LocalDate)
    suspend fun deleteItem(id: String)
    suspend fun reorder(orderedIds: List<String>)
    suspend fun clearAll()
    suspend fun replaceAll(items: List<GroceryItem>)
}
