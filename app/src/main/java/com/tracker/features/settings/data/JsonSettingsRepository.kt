package com.tracker.features.settings.data

import com.tracker.core.storage.JsonFileStore
import com.tracker.core.storage.WidgetRefreshNotifier
import com.tracker.features.settings.domain.AccentColor
import com.tracker.features.settings.domain.AppSettings
import com.tracker.features.settings.domain.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class JsonSettingsRepository(
    private val store: JsonFileStore<SettingsStoreDto>,
    private val widgetRefreshNotifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp
) : SettingsRepository {

    private val mutex = Mutex()
    private val settingsFlow = MutableStateFlow(AppSettings())
    private var loaded = false

    override fun observeSettings(): Flow<AppSettings> = flow {
        ensureLoaded()
        emitAll(settingsFlow)
    }

    override suspend fun getSettings(): AppSettings {
        ensureLoaded()
        return settingsFlow.value
    }

    override suspend fun setAccentColor(accentColor: AccentColor) {
        mutate { current -> current.copy(accentColor = accentColor) }
    }

    override suspend fun setWidgetTransparency(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        mutate { current -> current.copy(widgetTransparencyPercent = clamped) }
    }

    override suspend fun setWidgetGlassEffect(enabled: Boolean) {
        mutate { current -> current.copy(widgetGlassEffect = enabled) }
    }

    private suspend fun ensureLoaded() {
        mutex.withLock {
            loadLocked()
        }
    }

    private suspend fun loadLocked() {
        if (loaded) return
        settingsFlow.value = store.read().toDomain()
        loaded = true
    }

    private suspend fun mutate(transform: (AppSettings) -> AppSettings) {
        mutex.withLock {
            loadLocked()
            val updated = transform(settingsFlow.value).let { next ->
                next.copy(widgetTransparencyPercent = next.widgetTransparencyPercent.coerceIn(0, 100))
            }
            store.write(updated.toDto())
            settingsFlow.value = updated
        }
        widgetRefreshNotifier.refresh()
    }
}
