package com.tracker2027.features.widget.actions

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.tracker2027.features.widget.domain.WidgetDependenciesProvider
import com.tracker2027.features.widget.ui.TrackerWidget

class ToggleDailyTaskAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[WidgetActionKeys.TaskId] ?: return
        val dependencies = context.applicationContext as? WidgetDependenciesProvider ?: return
        dependencies.dailyRepository.toggleCompletion(taskId, dependencies.clock.today())
        TrackerWidget().updateAll(context)
    }
}
