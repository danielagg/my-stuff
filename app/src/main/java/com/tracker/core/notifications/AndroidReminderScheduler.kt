package com.tracker.core.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

class AndroidReminderScheduler(
    private val context: Context
) : ReminderScheduler {

    private val alarmManager: AlarmManager?
        get() = context.getSystemService(AlarmManager::class.java)

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    override fun syncAll(reminders: List<ScheduledReminder>) {
        cancelAll()
        val manager = alarmManager ?: return
        val now = System.currentTimeMillis()
        val scheduledCodes = mutableSetOf<String>()

        reminders.forEach { reminder ->
            if (reminder.triggerAtMillis <= now) return@forEach
            val pendingIntent = buildPendingIntent(reminder)
            scheduleAlarm(manager, reminder.triggerAtMillis, pendingIntent)
            scheduledCodes.add(reminder.requestCode.toString())
        }

        prefs.edit().putStringSet(KEY_CODES, scheduledCodes).apply()
    }

    override fun cancelAll() {
        val manager = alarmManager ?: return
        val existing = prefs.getStringSet(KEY_CODES, emptySet()).orEmpty()
        existing.forEach { codeStr ->
            val code = codeStr.toIntOrNull() ?: return@forEach
            val intent = Intent(context, ReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                manager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
        prefs.edit().remove(KEY_CODES).apply()
    }

    private fun scheduleAlarm(
        manager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            manager.canScheduleExactAlarms()
        if (canExact) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun buildPendingIntent(reminder: ScheduledReminder): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_ID, reminder.requestCode)
            putExtra(ReminderReceiver.EXTRA_TITLE, reminder.title)
            putExtra(ReminderReceiver.EXTRA_BODY, reminder.body)
            reminder.destination?.let { putExtra(ReminderReceiver.EXTRA_DESTINATION, it) }
        }
        return PendingIntent.getBroadcast(
            context,
            reminder.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private companion object {
        const val PREFS_NAME = "tracker_scheduled_reminders"
        const val KEY_CODES = "active_request_codes"
    }
}
