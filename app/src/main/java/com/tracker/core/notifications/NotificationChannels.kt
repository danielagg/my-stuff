package com.tracker.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.tracker.R

object NotificationChannels {
    const val REMINDERS_CHANNEL_ID = "tracker_reminders"

    fun ensureCreated(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            REMINDERS_CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        manager.createNotificationChannel(channel)
    }
}
