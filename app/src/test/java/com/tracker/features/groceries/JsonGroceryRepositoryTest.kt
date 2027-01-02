package com.tracker.features.groceries

import com.tracker.core.storage.JsonFileStore
import com.tracker.core.storage.WidgetRefreshNotifier
import com.tracker.core.time.Clock
import com.tracker.features.groceries.data.GroceryStoreDto
import com.tracker.features.groceries.data.JsonGroceryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class JsonGroceryRepositoryTest {

    private lateinit var tempFile: File
    private lateinit var fakeClock: FakeClock

    @Before
    fun setUp() {
        tempFile = File.createTempFile("groceries_test_", ".json")
        tempFile.delete()
        fakeClock = FakeClock(LocalDate.of(2027, 1, 10))
    }

    @After
    fun tearDown() {
        tempFile.delete()
        File(tempFile.parentFile, "${tempFile.name}.tmp").delete()
    }

    private fun createRepository(
        clock: Clock = fakeClock,
        notifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp
    ): JsonGroceryRepository {
        val store = JsonFileStore(tempFile, GroceryStoreDto.serializer(), { GroceryStoreDto() })
        return JsonGroceryRepository(store = store, clock = clock, widgetRefreshNotifier = notifier)
    }

    @Test
    fun addItems_ordersNewestFirstAndNotifiesWidget() = runTest {
        var refreshCount = 0
        val repo = createRepository(notifier = WidgetRefreshNotifier { refreshCount++ })

        val milk = repo.addItem("  Oat milk  ")
        val eggs = repo.addItem("Eggs")
        val bread = repo.addItem("Sourdough")

        assertEquals("Oat milk", milk.name)
        assertEquals(3, refreshCount)

        val items = repo.getItems()
        assertEquals(listOf(bread.id, eggs.id, milk.id), items.map { it.id })
        assertTrue(bread.createdAtMillis > eggs.createdAtMillis)
        assertTrue(eggs.createdAtMillis > milk.createdAtMillis)
    }

    @Test
    fun toggleItem_checksAndUnchecksOnDate() = runTest {
        val day = fakeClock.today()
        val repo = createRepository()
        val apples = repo.addItem("Apples")

        assertFalse(repo.getItems().single().isCheckedOn(day))
        assertTrue(repo.getItems().single().isActiveOn(day))

        repo.toggleItem(apples.id, day)
        val checked = repo.getItems().single()
        assertEquals(day, checked.checkedOnDate)
        assertTrue(checked.isCheckedOn(day))
        assertTrue(checked.isActiveOn(day))

        repo.toggleItem(apples.id, day)
        val unchecked = repo.getItems().single()
        assertNull(unchecked.checkedOnDate)
        assertFalse(unchecked.isCheckedOn(day))
    }

    @Test
    fun autoPrunesItemsCheckedOnEarlierDay_whileKeepingUncheckedItems() = runTest {
        val day1 = LocalDate.of(2027, 1, 10)
        val day2 = LocalDate.of(2027, 1, 11)
        fakeClock.currentDate = day1

        val repo1 = createRepository()
        val bought = repo1.addItem("Coffee")
        val unbought = repo1.addItem("Spinach")
        repo1.toggleItem(bought.id, day1)

        // Advance to next day and load from a fresh repository instance
        fakeClock.currentDate = day2
        val repo2 = createRepository()
        val loaded = repo2.getItems()

        assertEquals(listOf(unbought.id), loaded.map { it.id })
        assertEquals("Spinach", loaded.single().name)
        assertNull(loaded.single().checkedOnDate)
    }

    @Test
    fun deleteItem_removesItemAndNotifiesWidget() = runTest {
        var refreshCount = 0
        val repo = createRepository(notifier = WidgetRefreshNotifier { refreshCount++ })

        val a = repo.addItem("Bananas")
        val b = repo.addItem("Pasta")
        assertEquals(2, refreshCount)

        repo.deleteItem(a.id)
        assertEquals(3, refreshCount)
        assertEquals(listOf(b.id), repo.getItems().map { it.id })

        repo.deleteItem(b.id)
        assertEquals(4, refreshCount)
        assertTrue(repo.getItems().isEmpty())
    }

    @Test
    fun persistenceRoundTrip_survivesAcrossRepositoryInstances() = runTest {
        val day = fakeClock.today()
        val repo1 = createRepository()
        val first = repo1.addItem("Avocados")
        val second = repo1.addItem("Limes")
        repo1.toggleItem(first.id, day)

        val repo2 = createRepository()
        val loaded = repo2.observeItems().first()

        assertEquals(listOf(second.id, first.id), loaded.map { it.id })
        assertEquals("Limes", loaded[0].name)
        assertFalse(loaded[0].isCheckedOn(day))
        assertEquals("Avocados", loaded[1].name)
        assertTrue(loaded[1].isCheckedOn(day))
    }

    @Test
    fun reorder_persistsCustomOrderAndNewItemsStillGoToTop() = runTest {
        val repo1 = createRepository()
        val first = repo1.addItem("Milk")
        val second = repo1.addItem("Eggs")
        val third = repo1.addItem("Bread")
        assertEquals(listOf(third.id, second.id, first.id), repo1.getItems().map { it.id })

        repo1.reorder(listOf(first.id, third.id, second.id))
        assertEquals(listOf(first.id, third.id, second.id), repo1.getItems().map { it.id })

        val newest = repo1.addItem("Coffee")
        assertEquals(
            listOf(newest.id, first.id, third.id, second.id),
            repo1.getItems().map { it.id }
        )

        val repo2 = createRepository()
        assertEquals(
            listOf(newest.id, first.id, third.id, second.id),
            repo2.getItems().map { it.id }
        )
    }

    @Test
    fun clearAll_emptiesListPersistsAndNotifiesWidget() = runTest {
        var refreshCount = 0
        val repo1 = createRepository(notifier = WidgetRefreshNotifier { refreshCount++ })
        repo1.addItem("Milk")
        repo1.addItem("Eggs")
        assertEquals(2, refreshCount)

        repo1.clearAll()
        assertEquals(3, refreshCount)
        assertTrue(repo1.getItems().isEmpty())

        val repo2 = createRepository()
        assertTrue(repo2.getItems().isEmpty())
    }

    private class FakeClock(var currentDate: LocalDate) : Clock {
        override fun today(): LocalDate = currentDate
        override fun now(): LocalDateTime = currentDate.atTime(12, 0)
        override fun zoneId(): ZoneId = ZoneId.of("UTC")
    }
}
