package com.tracker2027.features.daily

import com.tracker2027.core.storage.JsonFileStore
import com.tracker2027.core.storage.WidgetRefreshNotifier
import com.tracker2027.features.daily.data.DailyStoreDto
import com.tracker2027.features.daily.data.JsonDailyRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.time.LocalDate

class DailyRepositoryTest {

    private lateinit var tempFile: File

    @Before
    fun setUp() {
        tempFile = File.createTempFile("daily_tasks_test_", ".json")
        tempFile.delete()
    }

    @After
    fun tearDown() {
        tempFile.delete()
        File(tempFile.parentFile, "${tempFile.name}.tmp").delete()
    }

    private fun createRepository(
        notifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp
    ): JsonDailyRepository {
        val store = JsonFileStore(
            file = tempFile,
            serializer = DailyStoreDto.serializer(),
            defaultValue = { DailyStoreDto() }
        )
        return JsonDailyRepository(store = store, widgetRefreshNotifier = notifier)
    }

    @Test
    fun addTasks_preservesCreationOrderAndNotifiesWidget() = runTest {
        var refreshCount = 0
        val repo = createRepository(WidgetRefreshNotifier { refreshCount++ })

        val first = repo.addTask("  Drink water  ")
        val second = repo.addTask("Walk 10k steps")

        assertEquals("Drink water", first.title)
        assertEquals(0, first.sortOrder)
        assertEquals(1, second.sortOrder)
        assertEquals(2, refreshCount)

        val tasks = repo.getTasks()
        assertEquals(listOf(first.id, second.id), tasks.map { it.id })
    }

    @Test
    fun toggleCompletion_andAutomaticDayReset() = runTest {
        val repo = createRepository()
        val task = repo.addTask("Stretch")
        val day1 = LocalDate.of(2027, 1, 1)
        val day2 = LocalDate.of(2027, 1, 2)

        assertFalse(repo.getTasks().single().isCompletedOn(day1))

        repo.toggleCompletion(task.id, day1)
        val afterCheck = repo.getTasks().single()
        assertTrue(afterCheck.isCompletedOn(day1))
        assertFalse(afterCheck.isCompletedOn(day2))

        repo.toggleCompletion(task.id, day1)
        assertFalse(repo.getTasks().single().isCompletedOn(day1))

        repo.toggleCompletion(task.id, day1)
        repo.toggleCompletion(task.id, day2)
        val afterDay2 = repo.getTasks().single()
        assertFalse(afterDay2.isCompletedOn(day1))
        assertTrue(afterDay2.isCompletedOn(day2))
    }

    @Test
    fun updateTitle_andDeleteTask() = runTest {
        val repo = createRepository()
        val a = repo.addTask("Read")
        val b = repo.addTask("Journal")

        repo.updateTitle(a.id, "Read 30 pages")
        assertEquals("Read 30 pages", repo.getTasks().first { it.id == a.id }.title)

        repo.deleteTask(a.id)
        val remaining = repo.getTasks()
        assertEquals(1, remaining.size)
        assertEquals(b.id, remaining.single().id)
        assertEquals(0, remaining.single().sortOrder)
    }

    @Test
    fun reorder_updatesSortOrder() = runTest {
        val repo = createRepository()
        val a = repo.addTask("First")
        val b = repo.addTask("Second")
        val c = repo.addTask("Third")

        repo.reorder(listOf(c.id, a.id, b.id))

        val reordered = repo.observeTasks().first()
        assertEquals(listOf(c.id, a.id, b.id), reordered.map { it.id })
        assertEquals(listOf(0, 1, 2), reordered.map { it.sortOrder })
    }

    @Test
    fun persistence_survivesAcrossRepositoryInstances() = runTest {
        val day1 = LocalDate.of(2027, 1, 1)
        val day2 = LocalDate.of(2027, 1, 2)

        val repo1 = createRepository()
        val first = repo1.addTask("Meditate")
        val second = repo1.addTask("Code")
        repo1.toggleCompletion(first.id, day1)
        repo1.reorder(listOf(second.id, first.id))

        val repo2 = createRepository()
        val loaded = repo2.observeTasks().first()

        assertEquals(listOf(second.id, first.id), loaded.map { it.id })
        assertEquals("Code", loaded[0].title)
        assertFalse(loaded[0].isCompletedOn(day1))
        assertEquals("Meditate", loaded[1].title)
        assertTrue(loaded[1].isCompletedOn(day1))
        assertFalse(loaded[1].isCompletedOn(day2))
    }
}
