package com.tracker.core.notifications

data class ScheduledReminder(
    val id: String,
    val title: String,
    val body: String,
    val triggerAtMillis: Long,
    val destination: String? = null
) {
    val requestCode: Int
        get() = id.hashCode() and 0x7FFFFFFF

    companion object {
        const val DESTINATION_SETTINGS = "settings"
    }
}
