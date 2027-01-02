package com.tracker.features.groceries.data

import com.tracker.core.storage.JsonFileStore
import com.tracker.core.storage.WidgetRefreshNotifier
import com.tracker.core.time.Clock
import com.tracker.features.groceries.domain.GroceryItem
import com.tracker.features.groceries.domain.GroceryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.util.UUID

class JsonGroceryRepository(
    private val store: JsonFileStore<GroceryStoreDto>,
    private val clock: Clock,
    private val widgetRefreshNotifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp,
    private val onDataMutated: suspend () -> Unit = {}
) : GroceryRepository {

    private val mutex = Mutex()
    private val itemsFlow = MutableStateFlow<List<GroceryItem>>(emptyList())
    private var loaded = false

    override fun observeItems(): Flow<List<GroceryItem>> = flow {
        ensureLoadedAndPruned()
        emitAll(itemsFlow)
    }

    override suspend fun getItems(): List<GroceryItem> {
        ensureLoadedAndPruned()
        return itemsFlow.value
    }

    override suspend fun addItem(name: String): GroceryItem {
        val cleaned = name.trim()
        lateinit var created: GroceryItem
        mutate { current ->
            val maxExisting = current.maxOfOrNull { it.createdAtMillis } ?: 0L
            val timestamp = maxOf(System.currentTimeMillis(), maxExisting + 1L)
            created = GroceryItem(
                id = UUID.randomUUID().toString(),
                name = cleaned,
                checkedOnDate = null,
                createdAtMillis = timestamp,
                sortOrder = 0
            )
            listOf(created) + current
        }
        return created
    }

    override suspend fun toggleItem(id: String, date: LocalDate) {
        mutate { current ->
            current.map { item ->
                if (item.id == id) {
                    val nextDate = if (item.checkedOnDate == date) null else date
                    item.copy(checkedOnDate = nextDate)
                } else {
                    item
                }
            }
        }
    }

    override suspend fun deleteItem(id: String) {
        mutate { current ->
            current.filterNot { it.id == id }
        }
    }

    override suspend fun clearAll() {
        mutate { emptyList() }
    }

    override suspend fun reorder(orderedIds: List<String>) {
        mutate { current ->
            val byId = current.associateBy { it.id }
            val seen = HashSet<String>(orderedIds.size)
            val reordered = buildList {
                for (id in orderedIds) {
                    val item = byId[id]
                    if (item != null && seen.add(id)) add(item)
                }
                for (item in current) {
                    if (seen.add(item.id)) add(item)
                }
            }
            reordered
        }
    }

    private suspend fun ensureLoadedAndPruned() {
        mutex.withLock {
            loadLocked()
            val today = clock.today()
            val current = itemsFlow.value
            val pruned = reindex(pruneExpired(current, today))
            if (pruned.size != current.size) {
                store.write(GroceryStoreDto(items = pruned.map { it.toDto() }))
                itemsFlow.value = pruned
            }
        }
    }

    private suspend fun loadLocked() {
        if (loaded) return
        val dto = store.read()
        val hasExplicitOrder = dto.items.all { it.sortOrder != null }
        val decoded = if (hasExplicitOrder) {
            dto.items
                .mapIndexed { idx, item -> item.toDomain(idx) }
                .sortedBy { it.sortOrder }
        } else {
            dto.items
                .sortedByDescending { it.createdAtMillis }
                .mapIndexed { idx, item -> item.toDomain(idx) }
        }
        val pruned = reindex(pruneExpired(decoded, clock.today()))
        if (pruned.size != decoded.size) {
            store.write(GroceryStoreDto(items = pruned.map { it.toDto() }))
        }
        itemsFlow.value = pruned
        loaded = true
    }

    private suspend fun mutate(transform: (List<GroceryItem>) -> List<GroceryItem>) {
        mutex.withLock {
            loadLocked()
            val today = clock.today()
            val active = pruneExpired(itemsFlow.value, today)
            val updated = reindex(pruneExpired(transform(active), today))
            store.write(GroceryStoreDto(items = updated.map { it.toDto() }))
            itemsFlow.value = updated
        }
        widgetRefreshNotifier.refresh()
        onDataMutated()
    }

    override suspend fun replaceAll(items: List<GroceryItem>) {
        mutex.withLock {
            val active = reindex(pruneExpired(items, clock.today()))
            store.write(GroceryStoreDto(items = active.map { it.toDto() }))
            itemsFlow.value = active
            loaded = true
        }
        widgetRefreshNotifier.refresh()
    }

    private fun reindex(items: List<GroceryItem>): List<GroceryItem> =
        items.mapIndexed { index, item -> item.copy(sortOrder = index) }

    private fun pruneExpired(items: List<GroceryItem>, today: LocalDate): List<GroceryItem> =
        items.filterNot { item ->
            val checkedDate = item.checkedOnDate
            checkedDate != null && checkedDate.isBefore(today)
        }
}
