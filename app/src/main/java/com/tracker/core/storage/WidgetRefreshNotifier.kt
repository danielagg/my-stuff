package com.tracker.core.storage

fun interface WidgetRefreshNotifier {
    suspend fun refresh()

    companion object {
        val NoOp = WidgetRefreshNotifier { }
    }
}
