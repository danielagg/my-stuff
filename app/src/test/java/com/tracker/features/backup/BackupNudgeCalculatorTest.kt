package com.tracker.features.backup

import com.tracker.core.notifications.ScheduledReminder
import com.tracker.features.backup.domain.BackupNudgeCalculator
import com.tracker.features.settings.domain.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BackupNudgeCalculatorTest {

    private val baseMillis = 1_800_000_000_000L
    private val twelveHoursMillis = 12L * 3_600_000L

    @Test
    fun schedulesNudge12HoursAfterFirstDataWithSettingsDestination() {
        val settings = AppSettings(
            backupNudgeFirstDataEpochMillis = baseMillis,
            backupFolderUri = null,
            backupNudgeCompleted = false
        )

        val reminder = BackupNudgeCalculator.calculate(settings, nowMillis = baseMillis + 1_000L)

        assertNotNull(reminder)
        assertEquals(BackupNudgeCalculator.NUDGE_REMINDER_ID, reminder!!.id)
        assertEquals(baseMillis + twelveHoursMillis, reminder.triggerAtMillis)
        assertEquals(ScheduledReminder.DESTINATION_SETTINGS, reminder.destination)
    }

    @Test
    fun suppressesNudgeWhenAutoBackupAlreadyEnabledOrCompletedOrNoDataYet() {
        val enabled = AppSettings(
            backupNudgeFirstDataEpochMillis = baseMillis,
            backupFolderUri = "content://tree/backup"
        )
        assertNull(BackupNudgeCalculator.calculate(enabled, baseMillis + 1_000L))

        val completed = AppSettings(
            backupNudgeFirstDataEpochMillis = baseMillis,
            backupNudgeCompleted = true
        )
        assertNull(BackupNudgeCalculator.calculate(completed, baseMillis + 1_000L))

        val noData = AppSettings(backupNudgeFirstDataEpochMillis = null)
        assertNull(BackupNudgeCalculator.calculate(noData, baseMillis + 1_000L))

        val elapsed = AppSettings(backupNudgeFirstDataEpochMillis = baseMillis)
        assertNull(BackupNudgeCalculator.calculate(elapsed, baseMillis + twelveHoursMillis + 1L))
    }
}
