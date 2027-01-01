package com.tracker.features.birthdays

import com.tracker.core.storage.JsonFileStore
import com.tracker.core.storage.WidgetRefreshNotifier
import com.tracker.features.birthdays.data.BirthdayStoreDto
import com.tracker.features.birthdays.data.JsonBirthdayRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class JsonBirthdayRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun createStore(file: File): JsonFileStore<BirthdayStoreDto> =
        JsonFileStore(
            file = file,
            serializer = BirthdayStoreDto.serializer(),
            defaultValue = { BirthdayStoreDto() }
        )

    @Test
    fun `addBirthday persists to disk triggers callbacks without deadlock and reloads cleanly`() = runTest {
        val file = File(tempFolder.root, "birthdays.json")
        var mutations = 0
        var widgetRefreshes = 0

        lateinit var repo: JsonBirthdayRepository
        repo = JsonBirthdayRepository(
            store = createStore(file),
            widgetRefreshNotifier = WidgetRefreshNotifier { widgetRefreshes++ },
            onBirthdaysMutated = {
                mutations++
                // Verify reading inside onBirthdaysMutated does not deadlock
                repo.getBirthdays()
            }
        )

        val created = repo.addBirthday(
            name = "  Alex  ",
            month = 7,
            day = 21,
            birthYear = 1995
        )

        assertEquals("Alex", created.name)
        assertEquals(7, created.month)
        assertEquals(21, created.day)
        assertEquals(1995, created.birthYear)
        assertEquals(1, mutations)
        assertEquals(1, widgetRefreshes)

        val reloaded = JsonBirthdayRepository(store = createStore(file))
        val items = reloaded.getBirthdays()
        assertEquals(1, items.size)
        assertEquals(created, items.single())
    }

    @Test
    fun `keeps birthdays deterministically sorted by month day then name case-insensitively`() = runTest {
        val file = File(tempFolder.root, "sorted.json")
        val repo = JsonBirthdayRepository(store = createStore(file))

        repo.addBirthday("Zoe", month = 12, day = 5, birthYear = null)
        repo.addBirthday("charlie", month = 3, day = 15, birthYear = 1990)
        repo.addBirthday("Alice", month = 3, day = 15, birthYear = 1992)
        repo.addBirthday("Bob", month = 3, day = 2, birthYear = null)
        repo.addBirthday("Dan", month = 1, day = 20, birthYear = 1988)

        val observed = repo.observeBirthdays().first()
        assertEquals(
            listOf("Dan", "Bob", "Alice", "charlie", "Zoe"),
            observed.map { it.name }
        )

        val reloaded = JsonBirthdayRepository(store = createStore(file))
        assertEquals(
            listOf("Dan", "Bob", "Alice", "charlie", "Zoe"),
            reloaded.getBirthdays().map { it.name }
        )
    }

    @Test
    fun `updateBirthday and deleteBirthday persist changes and fire callbacks`() = runTest {
        val file = File(tempFolder.root, "crud.json")
        var mutations = 0
        var widgetRefreshes = 0

        val repo = JsonBirthdayRepository(
            store = createStore(file),
            widgetRefreshNotifier = WidgetRefreshNotifier { widgetRefreshes++ },
            onBirthdaysMutated = { mutations++ }
        )

        val first = repo.addBirthday("Sam", month = 5, day = 10, birthYear = 1994)
        val second = repo.addBirthday("Mia", month = 8, day = 3, birthYear = null)
        assertEquals(2, mutations)
        assertEquals(2, widgetRefreshes)

        repo.updateBirthday(first.copy(name = "Samuel", month = 11, day = 1, birthYear = null))
        assertEquals(3, mutations)
        assertEquals(3, widgetRefreshes)

        val afterUpdate = repo.getBirthdays()
        assertEquals(listOf("Mia", "Samuel"), afterUpdate.map { it.name })
        assertNull(afterUpdate.last().birthYear)

        repo.deleteBirthday(second.id)
        assertEquals(4, mutations)
        assertEquals(4, widgetRefreshes)

        val reloaded = JsonBirthdayRepository(store = createStore(file))
        val remaining = reloaded.getBirthdays()
        assertEquals(1, remaining.size)
        assertEquals("Samuel", remaining.single().name)
    }
}
