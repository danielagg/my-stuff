package com.tracker.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tracker.app.navigation.TrackerAppShell
import com.tracker.app.splash.SplashOverlay
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.notifications.ReminderReceiver
import com.tracker.features.backup.ui.BackupViewModel
import com.tracker.features.birthdays.ui.BirthdaysViewModel
import com.tracker.features.daily.ui.DailyViewModel
import com.tracker.features.groceries.ui.GroceriesViewModel
import com.tracker.features.milestones.ui.MilestonesViewModel
import com.tracker.features.monthly.ui.MonthlyViewModel
import com.tracker.features.settings.ui.SettingsViewModel
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val viewModelFactory by lazy {
        TrackerViewModelFactory(application as TrackerApplication)
    }

    private val dailyViewModel: DailyViewModel by viewModels { viewModelFactory }
    private val groceriesViewModel: GroceriesViewModel by viewModels { viewModelFactory }
    private val monthlyViewModel: MonthlyViewModel by viewModels { viewModelFactory }
    private val milestonesViewModel: MilestonesViewModel by viewModels { viewModelFactory }
    private val birthdaysViewModel: BirthdaysViewModel by viewModels { viewModelFactory }
    private val settingsViewModel: SettingsViewModel by viewModels { viewModelFactory }
    private val backupViewModel: BackupViewModel by viewModels { viewModelFactory }

    private val pendingDestinationFlow = MutableStateFlow<String?>(null)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Local reminders automatically respect permission state */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        extractDestination(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )

        requestNotificationPermissionIfNeeded()

        setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            val pendingDestination by pendingDestinationFlow.collectAsStateWithLifecycle()

            LaunchedEffect(settings.accentColor) {
                val accent = settings.accentColor
                TrackerColors.applyAccent(
                    accentArgb = accent.accentArgb,
                    accentSoftArgb = accent.accentSoftArgb,
                    accentDarkArgb = accent.accentDarkArgb,
                    onAccentArgb = accent.onAccentArgb
                )
            }

            var showSplash by rememberSaveable { mutableStateOf(true) }
            Box(modifier = Modifier.fillMaxSize()) {
                TrackerAppShell(
                    dailyViewModel = dailyViewModel,
                    groceriesViewModel = groceriesViewModel,
                    monthlyViewModel = monthlyViewModel,
                    milestonesViewModel = milestonesViewModel,
                    birthdaysViewModel = birthdaysViewModel,
                    settingsViewModel = settingsViewModel,
                    backupViewModel = backupViewModel,
                    pendingDestination = pendingDestination,
                    onDestinationConsumed = { pendingDestinationFlow.value = null },
                    splashVisible = showSplash
                )
                SplashOverlay(
                    visible = showSplash,
                    onFinished = { showSplash = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractDestination(intent)
    }

    private fun extractDestination(intent: Intent?) {
        val destination = intent?.getStringExtra(ReminderReceiver.EXTRA_OPEN_DESTINATION)
        if (!destination.isNullOrBlank()) {
            pendingDestinationFlow.value = destination
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
