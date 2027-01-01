package com.tracker.features.settings.domain

data class AppSettings(
    val accentColor: AccentColor = AccentColor.PEACH,
    val widgetTransparencyPercent: Int = 0,
    val widgetGlassEffect: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val backupFolderUri: String? = null,
    val backupFolderLabel: String? = null,
    val lastBackupEpochMillis: Long? = null,
    val backupNudgeFirstDataEpochMillis: Long? = null,
    val backupNudgeCompleted: Boolean = false
) {
    val widgetBackgroundAlpha: Float
        get() = (1f - (widgetTransparencyPercent.coerceIn(0, 100) / 100f)).coerceIn(0f, 1f)

    val isAutoBackupEnabled: Boolean
        get() = !backupFolderUri.isNullOrBlank()
}
