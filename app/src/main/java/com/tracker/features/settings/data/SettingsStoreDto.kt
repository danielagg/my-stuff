package com.tracker.features.settings.data

import com.tracker.features.settings.domain.AccentColor
import com.tracker.features.settings.domain.AppSettings
import kotlinx.serialization.Serializable

@Serializable
data class SettingsStoreDto(
    val version: Int = 1,
    val accentColor: String = AccentColor.PEACH.name,
    val widgetTransparencyPercent: Int = 0,
    val widgetGlassEffect: Boolean = false
)

internal fun SettingsStoreDto.toDomain(): AppSettings = AppSettings(
    accentColor = runCatching { AccentColor.valueOf(accentColor) }.getOrDefault(AccentColor.PEACH),
    widgetTransparencyPercent = widgetTransparencyPercent.coerceIn(0, 100),
    widgetGlassEffect = widgetGlassEffect
)

internal fun AppSettings.toDto(): SettingsStoreDto = SettingsStoreDto(
    accentColor = accentColor.name,
    widgetTransparencyPercent = widgetTransparencyPercent.coerceIn(0, 100),
    widgetGlassEffect = widgetGlassEffect
)
