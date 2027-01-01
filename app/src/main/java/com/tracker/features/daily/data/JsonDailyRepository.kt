package com.tracker.features.daily.data

import com.tracker.core.storage.JsonFileStore
import com.tracker.core.storage.WidgetRefreshNotifier
import com.tracker.features.daily.domain.DailyRepository
import com.tracker.features.daily.domain.DailyTask
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.util.UUID

class JsonDailyRepository(
    private val store: JsonFileStore<DailyStoreDto>,
    private val widgetRefreshNotifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp,
    private val onDataMutated: suspend () -> Unit = {}
) : DailyRepository {

    private val mutex = Mutex()
    private val tasksFlow = MutableStateFlow<List<DailyTask>>(emptyList())
    private var loaded = false

    override fun observeTasks(): Flow<List<DailyTask>> = flow {
        ensureLoaded()
        emitAll(tasksFlow)
    }

    override suspend fun getTasks(): List<DailyTask> {
        ensureLoaded()
        return tasksFlow.value
    }

    override suspend fun addTask(title: String): DailyTask {
        val cleaned = title.trim()
        lateinit var created: DailyTask
        mutate { current ->
            val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
            created = DailyTask(
                id = UUID.randomUUID().toString(),
                title = cleaned,
                sortOrder = nextOrder,
                completedOnDate = null
            )
            current + created
        }
        return created
    }

    override suspend fun updateTitle(id: String, title: String) {
        val cleaned = title.trim()
        if (cleaned.isEmpty()) return
        mutate { current ->
            current.map { task ->
                if (task.id == id) task.copy(title = cleaned) else task
            }
        }
    }

    override suspend fun toggleCompletion(id: String, date: LocalDate) {
        mutate { current ->
            current.map { task ->
                if (task.id == id) {
                    val nextDate = if (task.completedOnDate == date) null else date
                    task.copy(completedOnDate = nextDate)
                } else {
                    task
                }
            }
        }
    }

    override suspend fun deleteTask(id: String) {
        mutate { current ->
            current
                .filterNot { it.id == id }
                .mapIndexed { index, task -> task.copy(sortOrder = index) }
        }
    }

    override suspend fun reorder(orderedIds: List<String>) {
        mutate { current ->
            val byId = current.associateBy { it.id }
            val reordered = orderedIds.mapNotNull { byId[it] }
            val remaining = current.filterNot { it.id in orderedIds.toSet() }
            (reordered + remaining).mapIndexed { index, task ->
                task.copy(sortOrder = index)
            }
        }
    }

    private suspend fun ensureLoaded() {
        if (loaded) return
        mutex.withLock {
            loadLocked()
        }
    }

    private suspend fun loadLocked() {
        if (loaded) return
        val dto = store.read()
        tasksFlow.value = dto.tasks
            .map { it.toDomain() }
            .sortedBy { it.sortOrder }
        loaded = true
    }

    private suspend fun mutate(transform: (List<DailyTask>) -> List<DailyTask>) {
        mutex.withLock {
            loadLocked()
            val updated = transform(tasksFlow.value).sortedBy { it.sortOrder }
            store.write(DailyStoreDto(tasks = updated.map { it.toDto() }))
            tasksFlow.value = updated
        }
        widgetRefreshNotifier.refresh()
        onDataMutated()
    }

    override suspend fun replaceAll(tasks: List<DailyTask>) {
        mutex.withLock {
            val normalized = tasks
                .sortedBy { it.sortOrder }
                .mapIndexed { index, task -> task.copy(sortOrder = index) }
            store.write(DailyStoreDto(tasks = normalized.map { it.toDto() }))
            tasksFlow.value = normalized
            loaded = true
        }
        widgetRefreshNotifier.refresh()
    }
}
