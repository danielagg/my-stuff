package com.tracker.features.settings.data

import com.tracker.features.settings.domain.AccentColor
import com.tracker.features.settings.domain.AppSettings
import kotlinx.serialization.Serializable

@Serializable
data class SettingsStoreDto(
    val version: Int = 1,
    val accentColor: String = AccentColor.PEACH.name,
    val widgetTransparencyPercent: Int = 0,
    val widgetGlassEffect: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val backupFolderUri: String? = null,
    val backupFolderLabel: String? = null,
    val lastBackupEpochMillis: Long? = null,
    val backupNudgeFirstDataEpochMillis: Long? = null,
    val backupNudgeCompleted: Boolean = false
)

internal fun SettingsStoreDto.toDomain(): AppSettings = AppSettings(
    accentColor = runCatching { AccentColor.valueOf(accentColor) }.getOrDefault(AccentColor.PEACH),
    widgetTransparencyPercent = widgetTransparencyPercent.coerceIn(0, 100),
    widgetGlassEffect = widgetGlassEffect,
    hasCompletedOnboarding = hasCompletedOnboarding,
    backupFolderUri = backupFolderUri,
    backupFolderLabel = backupFolderLabel,
    lastBackupEpochMillis = lastBackupEpochMillis,
    backupNudgeFirstDataEpochMillis = backupNudgeFirstDataEpochMillis,
    backupNudgeCompleted = backupNudgeCompleted
)

internal fun AppSettings.toDto(): SettingsStoreDto = SettingsStoreDto(
    accentColor = accentColor.name,
    widgetTransparencyPercent = widgetTransparencyPercent.coerceIn(0, 100),
    widgetGlassEffect = widgetGlassEffect,
    hasCompletedOnboarding = hasCompletedOnboarding,
    backupFolderUri = backupFolderUri,
    backupFolderLabel = backupFolderLabel,
    lastBackupEpochMillis = lastBackupEpochMillis,
    backupNudgeFirstDataEpochMillis = backupNudgeFirstDataEpochMillis,
    backupNudgeCompleted = backupNudgeCompleted
)
