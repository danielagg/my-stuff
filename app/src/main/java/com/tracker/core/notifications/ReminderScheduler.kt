package com.tracker.core.notifications

interface ReminderScheduler {
    fun syncAll(reminders: List<ScheduledReminder>)
    fun cancelAll()

    companion object {
        val NoOp = object : ReminderScheduler {
            override fun syncAll(reminders: List<ScheduledReminder>) = Unit
            override fun cancelAll() = Unit
        }
    }
}
