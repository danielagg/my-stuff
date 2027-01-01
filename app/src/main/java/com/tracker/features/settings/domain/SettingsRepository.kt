package com.tracker.features.settings.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun getSettings(): AppSettings
    suspend fun setAccentColor(accentColor: AccentColor)
    suspend fun setWidgetTransparency(percent: Int)
    suspend fun setWidgetGlassEffect(enabled: Boolean)
    suspend fun markOnboardingCompleted()
    suspend fun setBackupFolder(uri: String?, label: String?)
    suspend fun recordLastBackup(epochMillis: Long)
    suspend fun recordFirstDataTimestampIfUnset(epochMillis: Long)
    suspend fun markBackupNudgeCompleted()
    suspend fun applyRestoredAppearance(
        accentColor: AccentColor,
        widgetTransparencyPercent: Int,
        widgetGlassEffect: Boolean
    )
}
