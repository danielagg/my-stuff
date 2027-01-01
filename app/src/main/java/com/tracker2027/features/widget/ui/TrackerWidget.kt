package com.tracker2027.features.widget.ui

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import com.tracker2027.features.widget.domain.WidgetDependenciesProvider
import com.tracker2027.features.widget.domain.WidgetSnapshot
import com.tracker2027.features.widget.domain.WidgetSnapshotBuilder
import java.time.LocalDate

class TrackerWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadSnapshot(context)
        provideContent {
            TrackerWidgetContent(snapshot = snapshot)
        }
    }

    private suspend fun loadSnapshot(context: Context): WidgetSnapshot {
        val dependencies = context.applicationContext as? WidgetDependenciesProvider
            ?: return WidgetSnapshot(
                today = LocalDate.now(),
                upcomingTasks = emptyList(),
                dailyTasks = emptyList(),
                milestones = emptyList()
            )

        val today = dependencies.clock.today()
        val dailyTasks = dependencies.dailyRepository.getTasks()
        val monthlyTasks = dependencies.monthlyRepository.getAllTasks()
        val milestones = dependencies.milestoneRepository.getMilestones()

        return WidgetSnapshotBuilder.build(
            today = today,
            dailyTasks = dailyTasks,
            monthlyTasks = monthlyTasks,
            milestones = milestones
        )
    }
}
