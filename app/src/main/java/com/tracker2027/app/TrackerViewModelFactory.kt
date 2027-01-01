package com.tracker2027.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tracker2027.features.daily.ui.DailyViewModel
import com.tracker2027.features.milestones.ui.MilestonesViewModel
import com.tracker2027.features.monthly.ui.MonthlyViewModel

class TrackerViewModelFactory(
    private val app: TrackerApplication
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(DailyViewModel::class.java) ->
            DailyViewModel(app.dailyRepository, app.clock) as T

        modelClass.isAssignableFrom(MonthlyViewModel::class.java) ->
            MonthlyViewModel(app.monthlyRepository, app.clock) as T

        modelClass.isAssignableFrom(MilestonesViewModel::class.java) ->
            MilestonesViewModel(app.milestoneRepository) as T

        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
