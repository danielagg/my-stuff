package com.tracker.features.milestones.data

import com.tracker.core.storage.JsonFileStore
import com.tracker.core.storage.WidgetRefreshNotifier
import com.tracker.features.milestones.domain.Milestone
import com.tracker.features.milestones.domain.MilestoneProgress
import com.tracker.features.milestones.domain.MilestoneRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

class JsonMilestoneRepository(
    private val store: JsonFileStore<MilestoneStoreDto>,
    private val widgetRefreshNotifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp,
    private val onDataMutated: suspend () -> Unit = {}
) : MilestoneRepository {

    private val mutex = Mutex()
    private val state = MutableStateFlow<List<Milestone>>(emptyList())
    private var loaded = false

    override fun observeMilestones(): Flow<List<Milestone>> = flow {
        mutex.withLock { ensureLoadedLocked() }
        emitAll(state)
    }

    override suspend fun getMilestones(): List<Milestone> = mutex.withLock {
        ensureLoadedLocked()
        state.value
    }

    override suspend fun addMilestone(
        title: String,
        targetLabel: String,
        progress: MilestoneProgress
    ): Milestone {
        val created = mutex.withLock {
            ensureLoadedLocked()
            val current = state.value
            val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val milestone = Milestone(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                targetLabel = targetLabel.trim(),
                progress = progress,
                sortOrder = nextOrder
            )
            persistLocked(current + milestone)
            milestone
        }
        widgetRefreshNotifier.refresh()
        onDataMutated()
        return created
    }

    override suspend fun updateMilestone(milestone: Milestone) {
        val changed = mutex.withLock {
            ensureLoadedLocked()
            val current = state.value
            if (current.none { it.id == milestone.id }) return@withLock false
            val updated = current.map { existing ->
                if (existing.id == milestone.id) {
                    milestone.copy(
                        title = milestone.title.trim(),
                        targetLabel = milestone.targetLabel.trim()
                    )
                } else {
                    existing
                }
            }
            persistLocked(updated)
            true
        }
        if (changed) {
            widgetRefreshNotifier.refresh()
            onDataMutated()
        }
    }

    override suspend fun stepProgress(id: String, delta: Int) {
        val changed = mutex.withLock {
            ensureLoadedLocked()
            val current = state.value
            if (current.none { it.id == id }) return@withLock false
            val updated = current.map { milestone ->
                if (milestone.id != id) {
                    milestone
                } else {
                    val nextProgress = when (val p = milestone.progress) {
                        is MilestoneProgress.Count -> p.copy(
                            current = (p.current + delta).coerceAtLeast(0)
                        )
                        is MilestoneProgress.Percent -> p.copy(
                            value = (p.value + delta * 5).coerceIn(0, 100)
                        )
                    }
                    milestone.copy(progress = nextProgress)
                }
            }
            persistLocked(updated)
            true
        }
        if (changed) {
            widgetRefreshNotifier.refresh()
            onDataMutated()
        }
    }

    override suspend fun deleteMilestone(id: String) {
        val changed = mutex.withLock {
            ensureLoadedLocked()
            val current = state.value
            val remaining = current.filterNot { it.id == id }
            if (remaining.size == current.size) return@withLock false
            val reindexed = remaining.mapIndexed { index, item -> item.copy(sortOrder = index) }
            persistLocked(reindexed)
            true
        }
        if (changed) {
            widgetRefreshNotifier.refresh()
            onDataMutated()
        }
    }

    override suspend fun reorder(orderedIds: List<String>) {
        val changed = mutex.withLock {
            ensureLoadedLocked()
            val byId = state.value.associateBy { it.id }
            val reordered = buildList {
                val seen = HashSet<String>(orderedIds.size)
                for (id in orderedIds) {
                    val item = byId[id]
                    if (item != null && seen.add(id)) add(item)
                }
                for (item in state.value) {
                    if (seen.add(item.id)) add(item)
                }
            }.mapIndexed { index, item -> item.copy(sortOrder = index) }
            persistLocked(reordered)
            true
        }
        if (changed) {
            widgetRefreshNotifier.refresh()
            onDataMutated()
        }
    }

    override suspend fun replaceAll(milestones: List<Milestone>) {
        mutex.withLock {
            val normalized = milestones
                .sortedBy { it.sortOrder }
                .mapIndexed { index, item -> item.copy(sortOrder = index) }
            persistLocked(normalized)
            loaded = true
        }
        widgetRefreshNotifier.refresh()
    }

    private suspend fun ensureLoadedLocked() {
        if (loaded) return
        val dto = store.read()
        state.value = dto.milestones
            .map { it.toDomain() }
            .sortedBy { it.sortOrder }
        loaded = true
    }

    private suspend fun persistLocked(items: List<Milestone>) {
        val sorted = items.sortedBy { it.sortOrder }
        store.write(MilestoneStoreDto(milestones = sorted.map { it.toDto() }))
        state.value = sorted
    }
}
