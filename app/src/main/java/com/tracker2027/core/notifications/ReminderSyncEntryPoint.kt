package com.tracker2027.core.notifications

interface ReminderSyncEntryPoint {
    suspend fun syncReminders()
}
