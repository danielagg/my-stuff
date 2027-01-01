package com.tracker.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tracker.features.backup.ui.BackupViewModel
import com.tracker.features.birthdays.ui.BirthdaysViewModel
import com.tracker.features.daily.ui.DailyViewModel
import com.tracker.features.groceries.ui.GroceriesViewModel
import com.tracker.features.milestones.ui.MilestonesViewModel
import com.tracker.features.monthly.ui.MonthlyViewModel
import com.tracker.features.settings.ui.SettingsViewModel

class TrackerViewModelFactory(
    private val app: TrackerApplication
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(DailyViewModel::class.java) ->
            DailyViewModel(app.dailyRepository, app.clock) as T

        modelClass.isAssignableFrom(GroceriesViewModel::class.java) ->
            GroceriesViewModel(app.groceryRepository, app.clock) as T

        modelClass.isAssignableFrom(MonthlyViewModel::class.java) ->
            MonthlyViewModel(app.monthlyRepository, app.birthdayRepository, app.clock) as T

        modelClass.isAssignableFrom(MilestonesViewModel::class.java) ->
            MilestonesViewModel(app.milestoneRepository) as T

        modelClass.isAssignableFrom(BirthdaysViewModel::class.java) ->
            BirthdaysViewModel(app.birthdayRepository, app.clock) as T

        modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
            SettingsViewModel(app.settingsRepository) as T

        modelClass.isAssignableFrom(BackupViewModel::class.java) ->
            BackupViewModel(app.backupCoordinator, app.settingsRepository) as T

        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
