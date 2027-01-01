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
    private val widgetRefreshNotifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp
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
                createdAtMillis = timestamp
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

    override suspend fun clearChecked(date: LocalDate) {
        mutate { current ->
            current.filter { it.checkedOnDate == null }
        }
    }

    private suspend fun ensureLoadedAndPruned() {
        mutex.withLock {
            loadLocked()
            val today = clock.today()
            val current = itemsFlow.value
            val pruned = pruneExpired(current, today)
            if (pruned.size != current.size) {
                store.write(GroceryStoreDto(items = pruned.map { it.toDto() }))
                itemsFlow.value = pruned
            }
        }
    }

    private suspend fun loadLocked() {
        if (loaded) return
        val dto = store.read()
        val decoded = dto.items
            .map { it.toDomain() }
            .sortedByDescending { it.createdAtMillis }
        val pruned = pruneExpired(decoded, clock.today())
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
            val updated = pruneExpired(transform(active), today)
                .sortedByDescending { it.createdAtMillis }
            store.write(GroceryStoreDto(items = updated.map { it.toDto() }))
            itemsFlow.value = updated
        }
        widgetRefreshNotifier.refresh()
    }

    private fun pruneExpired(items: List<GroceryItem>, today: LocalDate): List<GroceryItem> =
        items.filterNot { item ->
            val checkedDate = item.checkedOnDate
            checkedDate != null && checkedDate.isBefore(today)
        }
}
