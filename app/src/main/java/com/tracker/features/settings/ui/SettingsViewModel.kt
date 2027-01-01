package com.tracker.features.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracker.features.settings.domain.AccentColor
import com.tracker.features.settings.domain.AppSettings
import com.tracker.features.settings.domain.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SettingsRepository
) : ViewModel() {

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    val settings: StateFlow<AppSettings> = repository.observeSettings()
        .onEach { _isLoaded.value = true }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    fun selectAccent(color: AccentColor) {
        viewModelScope.launch {
            repository.setAccentColor(color)
        }
    }

    fun setWidgetTransparency(percent: Int) {
        viewModelScope.launch {
            repository.setWidgetTransparency(percent.coerceIn(0, 100))
        }
    }

    fun toggleWidgetGlass(enabled: Boolean) {
        viewModelScope.launch {
            repository.setWidgetGlassEffect(enabled)
        }
    }

    fun markBackupNudgeCompleted() {
        viewModelScope.launch {
            repository.markBackupNudgeCompleted()
        }
    }
}
