package com.tracker.features.monthly.domain

import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

interface MonthlyRepository {
    fun observeAllTasks(): Flow<List<MonthlyTask>>
    fun observeTasksForMonth(month: YearMonth): Flow<List<MonthlyTask>>
    suspend fun getAllTasks(): List<MonthlyTask>
    suspend fun addTask(
        title: String,
        month: YearMonth,
        deadline: Deadline,
        repeatsMonthly: Boolean,
        reminderPolicy: ReminderPolicy
    ): List<MonthlyTask>
    suspend fun updateTask(task: MonthlyTask)
    suspend fun toggleCompletion(id: String)
    suspend fun deleteTask(id: String, scope: DeleteScope = DeleteScope.SINGLE_MONTH)
    suspend fun reorderMonth(month: YearMonth, orderedIds: List<String>)
    suspend fun replaceAll(tasks: List<MonthlyTask>)
}
