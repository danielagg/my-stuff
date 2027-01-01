package com.tracker.features.monthly.data

import com.tracker.core.storage.JsonFileStore
import com.tracker.core.storage.WidgetRefreshNotifier
import com.tracker.features.monthly.domain.Deadline
import com.tracker.features.monthly.domain.DeleteScope
import com.tracker.features.monthly.domain.MonthlyRepository
import com.tracker.features.monthly.domain.MonthlyTask
import com.tracker.features.monthly.domain.RecurrenceRule
import com.tracker.features.monthly.domain.ReminderPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.YearMonth
import java.util.UUID

class JsonMonthlyRepository(
    private val store: JsonFileStore<MonthlyStoreDto>,
    private val widgetRefreshNotifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp,
    private val onTasksMutated: suspend () -> Unit = {}
) : MonthlyRepository {

    private val mutex = Mutex()
    private val tasksFlow = MutableStateFlow<List<MonthlyTask>>(emptyList())
    private var loaded = false

    override fun observeAllTasks(): Flow<List<MonthlyTask>> =
        tasksFlow.onStart { ensureLoaded() }

    override fun observeTasksForMonth(month: YearMonth): Flow<List<MonthlyTask>> =
        observeAllTasks().map { tasks ->
            tasks.filter { it.month == month }.sortedBy { it.sortOrder }
        }

    override suspend fun getAllTasks(): List<MonthlyTask> {
        ensureLoaded()
        return tasksFlow.value
    }

    override suspend fun addTask(
        title: String,
        month: YearMonth,
        deadline: Deadline,
        repeatsMonthly: Boolean,
        reminderPolicy: ReminderPolicy
    ): List<MonthlyTask> {
        val cleanTitle = title.trim()
        val created = mutableListOf<MonthlyTask>()

        mutate { current ->
            val updated = current.toMutableList()
            val targetMonths = if (repeatsMonthly) buildMonthlyRange(month) else listOf(month)
            val targetDay = (deadline as? Deadline.Exact)?.date?.dayOfMonth
            val recurrence = if (repeatsMonthly) {
                RecurrenceRule.Monthly(UUID.randomUUID().toString(), targetDay)
            } else {
                RecurrenceRule.None
            }

            for (targetMonth in targetMonths) {
                val monthDeadline = targetDay?.let {
                    Deadline.Exact(targetMonth.atDay(it.coerceAtMost(targetMonth.lengthOfMonth())))
                } ?: Deadline.Vague
                val nextSortOrder = (updated.filter { it.month == targetMonth }
                    .maxOfOrNull { it.sortOrder } ?: -1) + 1
                val newTask = MonthlyTask(
                    id = UUID.randomUUID().toString(),
                    title = cleanTitle,
                    month = targetMonth,
                    deadline = monthDeadline,
                    sortOrder = nextSortOrder,
                    recurrence = recurrence,
                    reminderPolicy = reminderPolicy
                )
                updated.add(newTask)
                created.add(newTask)
            }
            updated
        }

        return created
    }

    override suspend fun updateTask(task: MonthlyTask) {
        mutate { current ->
            current.map { existing -> if (existing.id == task.id) task else existing }
        }
    }

    override suspend fun toggleCompletion(id: String) {
        mutate { current ->
            current.map { task ->
                if (task.id == id) task.copy(isCompleted = !task.isCompleted) else task
            }
        }
    }

    override suspend fun deleteTask(id: String, scope: DeleteScope) {
        mutate { current ->
            val target = current.firstOrNull { it.id == id } ?: return@mutate current
            val recurrence = target.recurrence
            if (scope == DeleteScope.THIS_AND_FUTURE && recurrence is RecurrenceRule.Monthly) {
                current.filterNot { candidate ->
                    val candidateRec = candidate.recurrence as? RecurrenceRule.Monthly
                    candidateRec?.seriesId == recurrence.seriesId && !candidate.month.isBefore(target.month)
                }
            } else {
                current.filterNot { it.id == id }
            }
        }
    }

    override suspend fun reorderMonth(month: YearMonth, orderedIds: List<String>) {
        val rankById = orderedIds.withIndex().associate { (index, id) -> id to index }
        mutate { current ->
            val fallbackStart = orderedIds.size
            val unrankedOrder = current
                .filter { it.month == month && it.id !in rankById }
                .sortedBy { it.sortOrder }
                .mapIndexed { idx, task -> task.id to (fallbackStart + idx) }
                .toMap()

            current.map { task ->
                if (task.month != month) {
                    task
                } else {
                    val newOrder = rankById[task.id] ?: unrankedOrder[task.id] ?: task.sortOrder
                    task.copy(sortOrder = newOrder)
                }
            }
        }
    }

    override suspend fun replaceAll(tasks: List<MonthlyTask>) {
        mutex.withLock {
            store.write(MonthlyStoreDto(tasks = tasks.map { MonthlyTaskDto.fromDomain(it) }))
            tasksFlow.value = tasks
            loaded = true
        }
        widgetRefreshNotifier.refresh()
    }

    private suspend fun ensureLoaded() {
        mutex.withLock {
            if (!loaded) {
                val dto = store.read()
                tasksFlow.value = dto.tasks.map { it.toDomain() }
                loaded = true
            }
        }
    }

    private suspend fun mutate(transform: (List<MonthlyTask>) -> List<MonthlyTask>) {
        mutex.withLock {
            if (!loaded) {
                val dto = store.read()
                tasksFlow.value = dto.tasks.map { it.toDomain() }
                loaded = true
            }
            val next = transform(tasksFlow.value)
            store.write(MonthlyStoreDto(tasks = next.map { MonthlyTaskDto.fromDomain(it) }))
            tasksFlow.value = next
        }
        onTasksMutated()
        widgetRefreshNotifier.refresh()
    }

    private fun buildMonthlyRange(startMonth: YearMonth): List<YearMonth> {
        val endMonth = YearMonth.of(startMonth.year, 12)
        if (startMonth.isAfter(endMonth)) return listOf(startMonth)
        val result = mutableListOf<YearMonth>()
        var current = startMonth
        while (!current.isAfter(endMonth)) {
            result.add(current)
            current = current.plusMonths(1)
        }
        return result
    }
}
