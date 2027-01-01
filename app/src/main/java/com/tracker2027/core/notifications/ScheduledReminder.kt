package com.tracker2027.core.notifications

data class ScheduledReminder(
    val id: String,
    val title: String,
    val body: String,
    val triggerAtMillis: Long
) {
    val requestCode: Int
        get() = id.hashCode() and 0x7FFFFFFF
}
