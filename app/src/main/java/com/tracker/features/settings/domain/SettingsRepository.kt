package com.tracker.features.settings.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun getSettings(): AppSettings
    suspend fun setAccentColor(accentColor: AccentColor)
    suspend fun setWidgetTransparency(percent: Int)
    suspend fun setWidgetGlassEffect(enabled: Boolean)
}
