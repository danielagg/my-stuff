package com.tracker.features.monthly.notifications

import com.tracker.core.notifications.ReminderScheduler
import com.tracker.core.time.Clock
import com.tracker.features.monthly.domain.MonthlyRepository

class MonthlyReminderSyncer(
    private val repository: MonthlyRepository,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
    private val calculator: MonthlyReminderCalculator = MonthlyReminderCalculator()
) {
    suspend fun sync() {
        val tasks = repository.getAllTasks()
        val reminders = calculator.calculate(
            tasks = tasks,
            now = clock.now(),
            zoneId = clock.zoneId()
        )
        scheduler.syncAll(reminders)
    }
}
