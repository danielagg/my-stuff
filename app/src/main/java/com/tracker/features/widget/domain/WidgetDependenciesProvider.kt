package com.tracker.features.widget.domain

import com.tracker.core.time.Clock
import com.tracker.features.birthdays.domain.BirthdayRepository
import com.tracker.features.daily.domain.DailyRepository
import com.tracker.features.groceries.domain.GroceryRepository
import com.tracker.features.milestones.domain.MilestoneRepository
import com.tracker.features.monthly.domain.MonthlyRepository
import com.tracker.features.settings.domain.SettingsRepository

interface WidgetDependenciesProvider {
    val dailyRepository: DailyRepository
    val monthlyRepository: MonthlyRepository
    val milestoneRepository: MilestoneRepository
    val groceryRepository: GroceryRepository
    val birthdayRepository: BirthdayRepository
    val settingsRepository: SettingsRepository
    val clock: Clock
}
