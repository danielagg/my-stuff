package com.tracker.app

import android.app.Application
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.notifications.AndroidReminderScheduler
import com.tracker.core.notifications.NotificationChannels
import com.tracker.core.notifications.ReminderScheduler
import com.tracker.core.notifications.ReminderSyncEntryPoint
import com.tracker.core.storage.JsonFileStore
import com.tracker.core.storage.WidgetRefreshNotifier
import com.tracker.core.time.Clock
import com.tracker.core.time.SystemClock
import com.tracker.features.backup.data.BackupCoordinator
import com.tracker.features.backup.data.SafBackupFileGateway
import com.tracker.features.backup.domain.BackupNudgeCalculator
import com.tracker.features.birthdays.data.BirthdayStoreDto
import com.tracker.features.birthdays.data.JsonBirthdayRepository
import com.tracker.features.birthdays.domain.BirthdayRepository
import com.tracker.features.birthdays.notifications.BirthdayReminderCalculator
import com.tracker.features.daily.data.DailyStoreDto
import com.tracker.features.daily.data.JsonDailyRepository
import com.tracker.features.daily.domain.DailyRepository
import com.tracker.features.groceries.data.GroceryStoreDto
import com.tracker.features.groceries.data.JsonGroceryRepository
import com.tracker.features.groceries.domain.GroceryDependenciesProvider
import com.tracker.features.groceries.domain.GroceryRepository
import com.tracker.features.milestones.data.JsonMilestoneRepository
import com.tracker.features.milestones.data.MilestoneStoreDto
import com.tracker.features.milestones.domain.MilestoneRepository
import com.tracker.features.monthly.data.JsonMonthlyRepository
import com.tracker.features.monthly.data.MonthlyStoreDto
import com.tracker.features.monthly.domain.MonthlyRepository
import com.tracker.features.monthly.notifications.MonthlyReminderCalculator
import com.tracker.features.settings.data.JsonSettingsRepository
import com.tracker.features.settings.data.SettingsStoreDto
import com.tracker.features.settings.domain.SettingsRepository
import com.tracker.features.widget.domain.WidgetDependenciesProvider
import com.tracker.features.widget.ui.GlanceWidgetRefreshNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

class TrackerApplication :
    Application(),
    WidgetDependenciesProvider,
    GroceryDependenciesProvider,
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
            widgetRefreshNotifier = widgetRefreshNotifier,
            onDataMutated = { onAnyUserDataMutated() }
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
            onTasksMutated = {
                syncReminders()
                onAnyUserDataMutated()
            }
        )
    }

    override val milestoneRepository: MilestoneRepository by lazy {
        JsonMilestoneRepository(
            store = JsonFileStore(
                file = File(filesDir, "milestones.json"),
                serializer = MilestoneStoreDto.serializer(),
                defaultValue = ::MilestoneStoreDto
            ),
            widgetRefreshNotifier = widgetRefreshNotifier,
            onDataMutated = { onAnyUserDataMutated() }
        )
    }

    override val groceryRepository: GroceryRepository by lazy {
        JsonGroceryRepository(
            store = JsonFileStore(
                file = File(filesDir, "groceries.json"),
                serializer = GroceryStoreDto.serializer(),
                defaultValue = ::GroceryStoreDto
            ),
            clock = clock,
            widgetRefreshNotifier = widgetRefreshNotifier,
            onDataMutated = { onAnyUserDataMutated() }
        )
    }

    override val birthdayRepository: BirthdayRepository by lazy {
        JsonBirthdayRepository(
            store = JsonFileStore(
                file = File(filesDir, "birthdays.json"),
                serializer = BirthdayStoreDto.serializer(),
                defaultValue = ::BirthdayStoreDto
            ),
            widgetRefreshNotifier = widgetRefreshNotifier,
            onBirthdaysMutated = {
                syncReminders()
                onAnyUserDataMutated()
            }
        )
    }

    override val settingsRepository: SettingsRepository by lazy {
        JsonSettingsRepository(
            store = JsonFileStore(
                file = File(filesDir, "settings.json"),
                serializer = SettingsStoreDto.serializer(),
                defaultValue = ::SettingsStoreDto
            ),
            widgetRefreshNotifier = widgetRefreshNotifier,
            onAppearanceMutated = { onAnyUserDataMutated() }
        )
    }

    val backupCoordinator: BackupCoordinator by lazy {
        BackupCoordinator(
            dailyRepository = dailyRepository,
            monthlyRepository = monthlyRepository,
            milestoneRepository = milestoneRepository,
            groceryRepository = groceryRepository,
            birthdayRepository = birthdayRepository,
            settingsRepository = settingsRepository,
            fileGateway = SafBackupFileGateway(this),
            clock = clock,
            onSyncReminders = { syncReminders() }
        )
    }

    private val monthlyReminderCalculator = MonthlyReminderCalculator()
    private val birthdayReminderCalculator = BirthdayReminderCalculator()

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureCreated(this)
        appScope.launch {
            val savedSettings = settingsRepository.getSettings()
            val accent = savedSettings.accentColor
            TrackerColors.applyAccent(
                accentArgb = accent.accentArgb,
                accentSoftArgb = accent.accentSoftArgb,
                accentDarkArgb = accent.accentDarkArgb,
                onAccentArgb = accent.onAccentArgb
            )
            if (!savedSettings.hasCompletedOnboarding && backupCoordinator.hasAnyUserData()) {
                settingsRepository.markOnboardingCompleted()
            }
            syncReminders()
        }
    }

    private fun onAnyUserDataMutated() {
        appScope.launch {
            runCatching { backupCoordinator.onDataMutated() }
        }
    }

    override suspend fun syncReminders() {
        runCatching {
            val now = clock.now()
            val zone = clock.zoneId()
            val nowMillis = now.atZone(zone).toInstant().toEpochMilli()
            val monthlyReminders = monthlyReminderCalculator.calculate(
                tasks = monthlyRepository.getAllTasks(),
                now = now,
                zoneId = zone
            )
            val birthdayReminders = birthdayReminderCalculator.calculate(
                birthdays = birthdayRepository.getBirthdays(),
                now = now,
                zoneId = zone
            )
            val backupNudge = listOfNotNull(
                BackupNudgeCalculator.calculate(
                    settings = settingsRepository.getSettings(),
                    nowMillis = nowMillis
                )
            )
            val combined = (monthlyReminders + birthdayReminders + backupNudge)
                .sortedBy { it.triggerAtMillis }
            reminderScheduler.syncAll(combined)
        }
    }
}
