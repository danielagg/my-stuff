package com.tracker.features.backup.domain

import com.tracker.core.notifications.ScheduledReminder
import com.tracker.features.settings.domain.AppSettings

object BackupNudgeCalculator {
    const val NUDGE_DELAY_HOURS = 12L
    const val NUDGE_REMINDER_ID = "backup_nudge_12h"

    private const val MILLIS_PER_HOUR = 3_600_000L

    fun calculate(settings: AppSettings, nowMillis: Long): ScheduledReminder? {
        if (settings.isAutoBackupEnabled) return null
        if (settings.backupNudgeCompleted) return null
        val firstDataMillis = settings.backupNudgeFirstDataEpochMillis ?: return null

        val triggerAt = firstDataMillis + NUDGE_DELAY_HOURS * MILLIS_PER_HOUR
        if (triggerAt <= nowMillis) return null

        return ScheduledReminder(
            id = NUDGE_REMINDER_ID,
            title = "Enable local backups?",
            body = "Pick a folder on your device so your data stays safe offline.",
            triggerAtMillis = triggerAt,
            destination = ScheduledReminder.DESTINATION_SETTINGS
        )
    }
}
