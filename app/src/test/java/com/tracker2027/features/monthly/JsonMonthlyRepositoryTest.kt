package com.tracker2027.features.monthly

import com.tracker2027.core.storage.JsonFileStore
import com.tracker2027.core.storage.WidgetRefreshNotifier
import com.tracker2027.features.monthly.data.JsonMonthlyRepository
import com.tracker2027.features.monthly.data.MonthlyStoreDto
import com.tracker2027.features.monthly.domain.Deadline
import com.tracker2027.features.monthly.domain.DeleteScope
import com.tracker2027.features.monthly.domain.RecurrenceRule
import com.tracker2027.features.monthly.domain.ReminderPolicy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

class JsonMonthlyRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun createStore(file: File): JsonFileStore<MonthlyStoreDto> =
        JsonFileStore(
            file = file,
            serializer = MonthlyStoreDto.serializer(),
            defaultValue = { MonthlyStoreDto() }
        )

    @Test
    fun `addTask non-recurring persists to disk and reloads cleanly`() = runTest {
        val file = File(tempFolder.root, "monthly.json")
        var mutations = 0
        var widgetRefreshes = 0

        lateinit var repo: JsonMonthlyRepository
        repo = JsonMonthlyRepository(
            store = createStore(file),
            widgetRefreshNotifier = WidgetRefreshNotifier { widgetRefreshes++ },
            onTasksMutated = {
                mutations++
                // Verify reading inside onTasksMutated does not deadlock
                repo.getAllTasks()
            }
        )

        val created = repo.addTask(
            title = "Renew passport",
            month = YearMonth.of(2027, 4),
            deadline = Deadline.Exact(LocalDate.of(2027, 4, 15)),
            repeatsMonthly = false,
            reminderPolicy = ReminderPolicy.DaysBefore(7)
        )

        assertEquals(1, created.size)
        assertEquals(1, mutations)
        assertEquals(1, widgetRefreshes)

        val reloaded = JsonMonthlyRepository(store = createStore(file))
        val tasks = reloaded.getAllTasks()
        assertEquals(1, tasks.size)
        assertEquals("Renew passport", tasks.single().title)
        assertEquals(Deadline.Exact(LocalDate.of(2027, 4, 15)), tasks.single().deadline)
        assertEquals(ReminderPolicy.DaysBefore(7), tasks.single().reminderPolicy)
    }

    @Test
    fun `addTask recurring populates through Dec 2027 and clamps dayOfMonth`() = runTest {
        val file = File(tempFolder.root, "recurring.json")
        val repo = JsonMonthlyRepository(store = createStore(file))

        val created = repo.addTask(
            title = "Pay rent",
            month = YearMonth.of(2027, 1),
            deadline = Deadline.Exact(LocalDate.of(2027, 1, 31)),
            repeatsMonthly = true,
            reminderPolicy = ReminderPolicy.DaysBefore(3)
        )

        assertEquals(12, created.size)
        val seriesIds = created.map { (it.recurrence as RecurrenceRule.Monthly).seriesId }.toSet()
        assertEquals(1, seriesIds.size)

        val febTask = created.first { it.month == YearMonth.of(2027, 2) }
        val aprTask = created.first { it.month == YearMonth.of(2027, 4) }
        val decTask = created.first { it.month == YearMonth.of(2027, 12) }

        assertEquals(Deadline.Exact(LocalDate.of(2027, 2, 28)), febTask.deadline)
        assertEquals(Deadline.Exact(LocalDate.of(2027, 4, 30)), aprTask.deadline)
        assertEquals(Deadline.Exact(LocalDate.of(2027, 12, 31)), decTask.deadline)
    }

    @Test
    fun `deleteTask supports SINGLE_MONTH and THIS_AND_FUTURE scopes`() = runTest {
        val file = File(tempFolder.root, "delete.json")
        val repo = JsonMonthlyRepository(store = createStore(file))

        val created = repo.addTask(
            title = "Gym membership",
            month = YearMonth.of(2027, 8),
            deadline = Deadline.Vague,
            repeatsMonthly = true,
            reminderPolicy = ReminderPolicy.EveryMonday
        )
        // Aug, Sep, Oct, Nov, Dec -> 5 instances
        assertEquals(5, created.size)

        val sepTask = created.first { it.month == YearMonth.of(2027, 9) }
        repo.deleteTask(sepTask.id, DeleteScope.SINGLE_MONTH)
        assertEquals(
            listOf(8, 10, 11, 12),
            repo.getAllTasks().map { it.month.monthValue }.sorted()
        )

        val octTask = created.first { it.month == YearMonth.of(2027, 10) }
        repo.deleteTask(octTask.id, DeleteScope.THIS_AND_FUTURE)
        assertEquals(
            listOf(8),
            repo.getAllTasks().map { it.month.monthValue }.sorted()
        )
    }

    @Test
    fun `toggleCompletion updateTask and reorderMonth persist accurately`() = runTest {
        val file = File(tempFolder.root, "reorder.json")
        val repo = JsonMonthlyRepository(store = createStore(file))
        val march = YearMonth.of(2027, 3)

        val a = repo.addTask("A", march, Deadline.Vague, false, ReminderPolicy.EveryMonday).single()
        val b = repo.addTask("B", march, Deadline.Vague, false, ReminderPolicy.EveryMonday).single()
        val c = repo.addTask("C", march, Deadline.Vague, false, ReminderPolicy.EveryMonday).single()

        repo.reorderMonth(march, listOf(c.id, a.id, b.id))
        val ordered = repo.observeTasksForMonth(march).first()
        assertEquals(listOf("C", "A", "B"), ordered.map { it.title })

        repo.toggleCompletion(a.id)
        assertTrue(repo.getAllTasks().first { it.id == a.id }.isCompleted)

        repo.updateTask(b.copy(title = "B updated"))
        val updatedB = repo.getAllTasks().first { it.id == b.id }
        assertEquals("B updated", updatedB.title)
        assertFalse(updatedB.isCompleted)
    }
}
