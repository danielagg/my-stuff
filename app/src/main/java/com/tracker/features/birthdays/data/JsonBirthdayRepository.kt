package com.tracker.features.birthdays.data

import com.tracker.core.storage.JsonFileStore
import com.tracker.core.storage.WidgetRefreshNotifier
import com.tracker.features.birthdays.domain.Birthday
import com.tracker.features.birthdays.domain.BirthdayRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.YearMonth
import java.util.UUID

class JsonBirthdayRepository(
    private val store: JsonFileStore<BirthdayStoreDto>,
    private val widgetRefreshNotifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp,
    private val onBirthdaysMutated: suspend () -> Unit = {}
) : BirthdayRepository {

    private val mutex = Mutex()
    private val state = MutableStateFlow<List<Birthday>>(emptyList())
    private var loaded = false

    override fun observeBirthdays(): Flow<List<Birthday>> = flow {
        mutex.withLock { ensureLoadedLocked() }
        emitAll(state)
    }

    override suspend fun getBirthdays(): List<Birthday> = mutex.withLock {
        ensureLoadedLocked()
        state.value
    }

    override suspend fun addBirthday(
        name: String,
        month: Int,
        day: Int,
        birthYear: Int?
    ): Birthday {
        val created = mutex.withLock {
            ensureLoadedLocked()
            val validMonth = month.coerceIn(1, 12)
            val maxDay = YearMonth.of(2024, validMonth).lengthOfMonth()
            val birthday = Birthday(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                month = validMonth,
                day = day.coerceIn(1, maxDay),
                birthYear = birthYear
            )
            persistLocked(state.value + birthday)
            birthday
        }
        notifyMutated()
        return created
    }

    override suspend fun updateBirthday(birthday: Birthday) {
        val changed = mutex.withLock {
            ensureLoadedLocked()
            val current = state.value
            if (current.none { it.id == birthday.id }) return@withLock false
            val validMonth = birthday.month.coerceIn(1, 12)
            val maxDay = YearMonth.of(2024, validMonth).lengthOfMonth()
            val sanitized = birthday.copy(
                name = birthday.name.trim(),
                month = validMonth,
                day = birthday.day.coerceIn(1, maxDay)
            )
            val updated = current.map { existing ->
                if (existing.id == sanitized.id) sanitized else existing
            }
            persistLocked(updated)
            true
        }
        if (changed) notifyMutated()
    }

    override suspend fun deleteBirthday(id: String) {
        val changed = mutex.withLock {
            ensureLoadedLocked()
            val current = state.value
            val remaining = current.filterNot { it.id == id }
            if (remaining.size == current.size) return@withLock false
            persistLocked(remaining)
            true
        }
        if (changed) notifyMutated()
    }

    override suspend fun replaceAll(birthdays: List<Birthday>) {
        mutex.withLock {
            persistLocked(birthdays)
            loaded = true
        }
        widgetRefreshNotifier.refresh()
    }

    private suspend fun ensureLoadedLocked() {
        if (loaded) return
        val dto = store.read()
        state.value = dto.birthdays
            .map { it.toDomain() }
            .sortedWith(birthdayComparator)
        loaded = true
    }

    private suspend fun persistLocked(items: List<Birthday>) {
        val sorted = items.sortedWith(birthdayComparator)
        store.write(BirthdayStoreDto(birthdays = sorted.map { it.toDto() }))
        state.value = sorted
    }

    private suspend fun notifyMutated() {
        onBirthdaysMutated()
        widgetRefreshNotifier.refresh()
    }

    companion object {
        private val birthdayComparator: Comparator<Birthday> =
            compareBy<Birthday>({ it.month }, { it.day }, { it.name.lowercase() })
    }
}
