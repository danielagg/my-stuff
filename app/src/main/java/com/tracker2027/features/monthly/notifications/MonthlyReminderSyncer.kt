package com.tracker2027.features.monthly.notifications

import com.tracker2027.core.notifications.ReminderScheduler
import com.tracker2027.core.time.Clock
import com.tracker2027.features.monthly.domain.MonthlyRepository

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
