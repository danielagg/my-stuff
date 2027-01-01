package com.tracker2027.features.widget.domain

import com.tracker2027.core.time.Clock
import com.tracker2027.features.daily.domain.DailyRepository
import com.tracker2027.features.milestones.domain.MilestoneRepository
import com.tracker2027.features.monthly.domain.MonthlyRepository

interface WidgetDependenciesProvider {
    val dailyRepository: DailyRepository
    val monthlyRepository: MonthlyRepository
    val milestoneRepository: MilestoneRepository
    val clock: Clock
}
