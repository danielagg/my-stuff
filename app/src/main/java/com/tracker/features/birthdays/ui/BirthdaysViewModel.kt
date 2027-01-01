package com.tracker.features.birthdays.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tracker.core.time.Clock
import com.tracker.features.birthdays.domain.Birthday
import com.tracker.features.birthdays.domain.BirthdayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BirthdaysViewModel(
    private val repository: BirthdayRepository,
    private val clock: Clock
) : ViewModel() {

    private val todayFlow = MutableStateFlow(clock.today())

    val uiState: StateFlow<BirthdaysUiState> = combine(
        repository.observeBirthdays(),
        todayFlow
    ) { birthdays, today ->
        val items = birthdays
            .map { it.toUi(today) }
            .sortedWith(compareBy<BirthdayItemUi>({ it.daysUntil }, { it.birthday.name.lowercase() }))
        BirthdaysUiState(today = today, items = items)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BirthdaysUiState(today = clock.today())
    )

    fun refreshDate() {
        val currentDate = clock.today()
        if (todayFlow.value != currentDate) {
            todayFlow.value = currentDate
        }
    }

    fun addBirthday(name: String, month: Int, day: Int, birthYear: Int?) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.addBirthday(cleaned, month, day, birthYear)
        }
    }

    fun updateBirthday(birthday: Birthday) {
        val cleaned = birthday.name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.updateBirthday(birthday.copy(name = cleaned))
        }
    }

    fun deleteBirthday(id: String) {
        viewModelScope.launch {
            repository.deleteBirthday(id)
        }
    }

    companion object {
        fun factory(repository: BirthdayRepository, clock: Clock): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BirthdaysViewModel(repository, clock) as T
                }
            }
    }
}
