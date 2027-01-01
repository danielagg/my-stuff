package com.tracker.features.daily.domain

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface DailyRepository {
    fun observeTasks(): Flow<List<DailyTask>>
    suspend fun getTasks(): List<DailyTask>
    suspend fun addTask(title: String): DailyTask
    suspend fun updateTitle(id: String, title: String)
    suspend fun toggleCompletion(id: String, date: LocalDate)
    suspend fun deleteTask(id: String)
    suspend fun reorder(orderedIds: List<String>)
    suspend fun replaceAll(tasks: List<DailyTask>)
}
