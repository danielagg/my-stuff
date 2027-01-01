package com.tracker.features.backup.data

import com.tracker.features.backup.domain.BackupAppearance
import com.tracker.features.backup.domain.BackupSnapshot
import com.tracker.features.backup.domain.RestoreSummary
import com.tracker.features.birthdays.domain.BirthdayRepository
import com.tracker.features.daily.domain.DailyRepository
import com.tracker.features.groceries.domain.GroceryRepository
import com.tracker.features.milestones.domain.MilestoneRepository
import com.tracker.features.monthly.domain.MonthlyRepository
import com.tracker.features.settings.domain.SettingsRepository

internal class BackupSnapshotStore(
    private val dailyRepository: DailyRepository,
    private val monthlyRepository: MonthlyRepository,
    private val milestoneRepository: MilestoneRepository,
    private val groceryRepository: GroceryRepository,
    private val birthdayRepository: BirthdayRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend fun readSnapshot(): BackupSnapshot {
        val settings = settingsRepository.getSettings()
        return BackupSnapshot(
            dailyTasks = dailyRepository.getTasks(),
            monthlyTasks = monthlyRepository.getAllTasks(),
            milestones = milestoneRepository.getMilestones(),
            groceries = groceryRepository.getItems(),
            birthdays = birthdayRepository.getBirthdays(),
            appearance = BackupAppearance(
                accentColor = settings.accentColor,
                widgetTransparencyPercent = settings.widgetTransparencyPercent,
                widgetGlassEffect = settings.widgetGlassEffect
            )
        )
    }

    suspend fun applySnapshot(snapshot: BackupSnapshot): RestoreSummary {
        dailyRepository.replaceAll(snapshot.dailyTasks)
        monthlyRepository.replaceAll(snapshot.monthlyTasks)
        milestoneRepository.replaceAll(snapshot.milestones)
        groceryRepository.replaceAll(snapshot.groceries)
        birthdayRepository.replaceAll(snapshot.birthdays)
        snapshot.appearance?.let { appearance ->
            settingsRepository.applyRestoredAppearance(
                accentColor = appearance.accentColor,
                widgetTransparencyPercent = appearance.widgetTransparencyPercent,
                widgetGlassEffect = appearance.widgetGlassEffect
            )
        }
        return RestoreSummary(
            dailyCount = snapshot.dailyTasks.size,
            monthlyCount = snapshot.monthlyTasks.size,
            milestonesCount = snapshot.milestones.size,
            groceriesCount = snapshot.groceries.size,
            birthdaysCount = snapshot.birthdays.size
        )
    }

    suspend fun hasAnyUserData(): Boolean =
        dailyRepository.getTasks().isNotEmpty() ||
            monthlyRepository.getAllTasks().isNotEmpty() ||
            milestoneRepository.getMilestones().isNotEmpty() ||
            groceryRepository.getItems().isNotEmpty() ||
            birthdayRepository.getBirthdays().isNotEmpty()
}
