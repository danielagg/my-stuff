package com.tracker2027.app

import android.Manifest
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
import androidx.core.content.ContextCompat
import com.tracker2027.app.navigation.TrackerAppShell
import com.tracker2027.features.daily.ui.DailyViewModel
import com.tracker2027.features.milestones.ui.MilestonesViewModel
import com.tracker2027.features.monthly.ui.MonthlyViewModel

class MainActivity : ComponentActivity() {

    private val viewModelFactory by lazy {
        TrackerViewModelFactory(application as TrackerApplication)
    }

    private val dailyViewModel: DailyViewModel by viewModels { viewModelFactory }
    private val monthlyViewModel: MonthlyViewModel by viewModels { viewModelFactory }
    private val milestonesViewModel: MilestonesViewModel by viewModels { viewModelFactory }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Local reminders automatically respect permission state */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )

        requestNotificationPermissionIfNeeded()

        setContent {
            TrackerAppShell(
                dailyViewModel = dailyViewModel,
                monthlyViewModel = monthlyViewModel,
                milestonesViewModel = milestonesViewModel
            )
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
