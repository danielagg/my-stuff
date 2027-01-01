package com.tracker2027.app

import android.app.Application
import com.tracker2027.core.notifications.AndroidReminderScheduler
import com.tracker2027.core.notifications.NotificationChannels
import com.tracker2027.core.notifications.ReminderScheduler
import com.tracker2027.core.notifications.ReminderSyncEntryPoint
import com.tracker2027.core.storage.JsonFileStore
import com.tracker2027.core.storage.WidgetRefreshNotifier
import com.tracker2027.core.time.Clock
import com.tracker2027.core.time.SystemClock
import com.tracker2027.features.daily.data.DailyStoreDto
import com.tracker2027.features.daily.data.JsonDailyRepository
import com.tracker2027.features.daily.domain.DailyRepository
import com.tracker2027.features.milestones.data.JsonMilestoneRepository
import com.tracker2027.features.milestones.data.MilestoneStoreDto
import com.tracker2027.features.milestones.domain.MilestoneRepository
import com.tracker2027.features.monthly.data.JsonMonthlyRepository
import com.tracker2027.features.monthly.data.MonthlyStoreDto
import com.tracker2027.features.monthly.domain.MonthlyRepository
import com.tracker2027.features.monthly.notifications.MonthlyReminderSyncer
import com.tracker2027.features.widget.domain.WidgetDependenciesProvider
import com.tracker2027.features.widget.ui.GlanceWidgetRefreshNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

class TrackerApplication :
    Application(),
    WidgetDependenciesProvider,
    ReminderSyncEntryPoint {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val clock: Clock by lazy { SystemClock() }

    private val widgetRefreshNotifier: WidgetRefreshNotifier by lazy {
        GlanceWidgetRefreshNotifier(this)
    }

    private val reminderScheduler: ReminderScheduler by lazy {
        AndroidReminderScheduler(this)
    }

    override val dailyRepository: DailyRepository by lazy {
        JsonDailyRepository(
            store = JsonFileStore(
                file = File(filesDir, "daily_tasks.json"),
                serializer = DailyStoreDto.serializer(),
                defaultValue = ::DailyStoreDto
            ),
            widgetRefreshNotifier = widgetRefreshNotifier
        )
    }

    override val monthlyRepository: MonthlyRepository by lazy {
        JsonMonthlyRepository(
            store = JsonFileStore(
                file = File(filesDir, "monthly_tasks.json"),
                serializer = MonthlyStoreDto.serializer(),
                defaultValue = ::MonthlyStoreDto
            ),
            widgetRefreshNotifier = widgetRefreshNotifier,
            onTasksMutated = { syncReminders() }
        )
    }

    override val milestoneRepository: MilestoneRepository by lazy {
        JsonMilestoneRepository(
            store = JsonFileStore(
                file = File(filesDir, "milestones.json"),
                serializer = MilestoneStoreDto.serializer(),
                defaultValue = ::MilestoneStoreDto
            ),
            widgetRefreshNotifier = widgetRefreshNotifier
        )
    }

    private val reminderSyncer: MonthlyReminderSyncer by lazy {
        MonthlyReminderSyncer(
            repository = monthlyRepository,
            scheduler = reminderScheduler,
            clock = clock
        )
    }

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureCreated(this)
        appScope.launch {
            syncReminders()
        }
    }

    override suspend fun syncReminders() {
        runCatching { reminderSyncer.sync() }
    }
}
