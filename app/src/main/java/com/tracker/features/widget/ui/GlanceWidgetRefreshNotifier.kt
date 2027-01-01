package com.tracker.features.widget.ui

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.tracker.core.storage.WidgetRefreshNotifier

class GlanceWidgetRefreshNotifier(
    private val context: Context
) : WidgetRefreshNotifier {
    override suspend fun refresh() {
        runCatching { TrackerWidget().updateAll(context) }
    }
}
