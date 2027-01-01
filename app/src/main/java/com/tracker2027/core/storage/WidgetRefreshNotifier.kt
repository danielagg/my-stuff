package com.tracker2027.core.storage

fun interface WidgetRefreshNotifier {
    suspend fun refresh()

    companion object {
        val NoOp = WidgetRefreshNotifier { }
    }
}
