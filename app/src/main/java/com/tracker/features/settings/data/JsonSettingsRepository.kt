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
    private val widgetRefreshNotifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp,
    private val onAppearanceMutated: suspend () -> Unit = {}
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
        mutate(refreshWidget = true, notifyBackup = true) { current ->
            current.copy(accentColor = accentColor)
        }
    }

    override suspend fun setWidgetTransparency(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        mutate(refreshWidget = true, notifyBackup = true) { current ->
            current.copy(widgetTransparencyPercent = clamped)
        }
    }

    override suspend fun setWidgetGlassEffect(enabled: Boolean) {
        mutate(refreshWidget = true, notifyBackup = true) { current ->
            current.copy(widgetGlassEffect = enabled)
        }
    }

    override suspend fun markOnboardingCompleted() {
        mutate(refreshWidget = false, notifyBackup = false) { current ->
            current.copy(hasCompletedOnboarding = true)
        }
    }

    override suspend fun setBackupFolder(uri: String?, label: String?) {
        mutate(refreshWidget = false, notifyBackup = false) { current ->
            current.copy(
                backupFolderUri = uri,
                backupFolderLabel = label,
                backupNudgeCompleted = if (uri != null) true else current.backupNudgeCompleted
            )
        }
    }

    override suspend fun recordLastBackup(epochMillis: Long) {
        mutate(refreshWidget = false, notifyBackup = false) { current ->
            current.copy(lastBackupEpochMillis = epochMillis)
        }
    }

    override suspend fun recordFirstDataTimestampIfUnset(epochMillis: Long) {
        mutate(refreshWidget = false, notifyBackup = false) { current ->
            if (current.backupNudgeFirstDataEpochMillis != null) current
            else current.copy(backupNudgeFirstDataEpochMillis = epochMillis)
        }
    }

    override suspend fun markBackupNudgeCompleted() {
        mutate(refreshWidget = false, notifyBackup = false) { current ->
            current.copy(backupNudgeCompleted = true)
        }
    }

    override suspend fun applyRestoredAppearance(
        accentColor: AccentColor,
        widgetTransparencyPercent: Int,
        widgetGlassEffect: Boolean
    ) {
        mutate(refreshWidget = true, notifyBackup = false) { current ->
            current.copy(
                accentColor = accentColor,
                widgetTransparencyPercent = widgetTransparencyPercent.coerceIn(0, 100),
                widgetGlassEffect = widgetGlassEffect
            )
        }
    }

    private suspend fun ensureLoaded() {
        mutex.withLock { loadLocked() }
    }

    private suspend fun loadLocked() {
        if (loaded) return
        settingsFlow.value = store.read().toDomain()
        loaded = true
    }

    private suspend fun mutate(
        refreshWidget: Boolean,
        notifyBackup: Boolean,
        transform: (AppSettings) -> AppSettings
    ) {
        var changed = false
        mutex.withLock {
            loadLocked()
            val prev = settingsFlow.value
            val updated = transform(prev).let { next ->
                next.copy(widgetTransparencyPercent = next.widgetTransparencyPercent.coerceIn(0, 100))
            }
            if (updated != prev) {
                store.write(updated.toDto())
                settingsFlow.value = updated
                changed = true
            }
        }
        if (changed) {
            if (refreshWidget) widgetRefreshNotifier.refresh()
            if (notifyBackup) onAppearanceMutated()
        }
    }
}
