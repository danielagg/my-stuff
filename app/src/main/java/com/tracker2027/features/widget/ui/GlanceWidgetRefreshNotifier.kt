package com.tracker2027.features.widget.ui

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.tracker2027.core.storage.WidgetRefreshNotifier

class GlanceWidgetRefreshNotifier(
    private val context: Context
) : WidgetRefreshNotifier {
    override suspend fun refresh() {
        runCatching { TrackerWidget().updateAll(context) }
    }
}
