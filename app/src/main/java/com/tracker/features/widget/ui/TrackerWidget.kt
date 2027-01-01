package com.tracker.features.widget.ui

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import com.tracker.features.birthdays.domain.Birthday
import com.tracker.features.daily.domain.DailyTask
import com.tracker.features.groceries.domain.GroceryItem
import com.tracker.features.milestones.domain.Milestone
import com.tracker.features.monthly.domain.MonthlyTask
import com.tracker.features.settings.domain.AppSettings
import com.tracker.features.widget.domain.WidgetDependenciesProvider
import com.tracker.features.widget.domain.WidgetSnapshot
import com.tracker.features.widget.domain.WidgetSnapshotBuilder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

class TrackerWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dependencies = context.applicationContext as? WidgetDependenciesProvider
        val initialSnapshot = loadSnapshot(dependencies)

        provideContent {
            val snapshot by remember(dependencies) {
                observeSnapshot(dependencies)
            }.collectAsState(initial = initialSnapshot)

            TrackerWidgetContent(snapshot = snapshot)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun observeSnapshot(dependencies: WidgetDependenciesProvider?): Flow<WidgetSnapshot> {
        if (dependencies == null) return flowOf(emptySnapshot())
        return combine(
            dependencies.dailyRepository.observeTasks(),
            dependencies.monthlyRepository.observeAllTasks(),
            dependencies.milestoneRepository.observeMilestones(),
            dependencies.groceryRepository.observeItems(),
            dependencies.birthdayRepository.observeBirthdays(),
            dependencies.settingsRepository.observeSettings()
        ) { values ->
            WidgetSnapshotBuilder.build(
                today = dependencies.clock.today(),
                dailyTasks = values[0] as List<DailyTask>,
                monthlyTasks = values[1] as List<MonthlyTask>,
                milestones = values[2] as List<Milestone>,
                groceryItems = values[3] as List<GroceryItem>,
                birthdays = values[4] as List<Birthday>,
                settings = values[5] as AppSettings
            )
        }
    }

    private suspend fun loadSnapshot(dependencies: WidgetDependenciesProvider?): WidgetSnapshot {
        if (dependencies == null) return emptySnapshot()
        return WidgetSnapshotBuilder.build(
            today = dependencies.clock.today(),
            dailyTasks = dependencies.dailyRepository.getTasks(),
            monthlyTasks = dependencies.monthlyRepository.getAllTasks(),
            milestones = dependencies.milestoneRepository.getMilestones(),
            groceryItems = dependencies.groceryRepository.getItems(),
            birthdays = dependencies.birthdayRepository.getBirthdays(),
            settings = dependencies.settingsRepository.getSettings()
        )
    }

    private fun emptySnapshot(): WidgetSnapshot = WidgetSnapshot(
        today = LocalDate.now(),
        upcomingTasks = emptyList(),
        dailyTasks = emptyList(),
        milestones = emptyList(),
        grocerySummary = null,
        upcomingBirthdays = emptyList(),
        settings = AppSettings()
    )
}
