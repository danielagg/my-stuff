package com.tracker.core.notifications

interface ReminderSyncEntryPoint {
    suspend fun syncReminders()
}
