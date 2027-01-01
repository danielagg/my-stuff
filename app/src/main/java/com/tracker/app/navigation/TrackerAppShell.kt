package com.tracker.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.features.daily.ui.DailyScreen
import com.tracker.features.daily.ui.DailyViewModel
import com.tracker.features.groceries.ui.GroceriesViewModel
import com.tracker.features.milestones.ui.MilestonesScreen
import com.tracker.features.milestones.ui.MilestonesViewModel
import com.tracker.features.monthly.ui.MonthlyScreen
import com.tracker.features.monthly.ui.MonthlyViewModel
import com.tracker.features.settings.ui.SettingsScreen
import com.tracker.features.settings.ui.SettingsViewModel

@Composable
fun TrackerAppShell(
    dailyViewModel: DailyViewModel,
    groceriesViewModel: GroceriesViewModel,
    monthlyViewModel: MonthlyViewModel,
    milestonesViewModel: MilestonesViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(TrackerTab.DAILY) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrackerColors.Background)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                TrackerTab.DAILY -> DailyScreen(
                    viewModel = dailyViewModel,
                    groceriesViewModel = groceriesViewModel
                )
                TrackerTab.MONTHS -> MonthlyScreen(viewModel = monthlyViewModel)
                TrackerTab.MILESTONES -> MilestonesScreen(viewModel = milestonesViewModel)
                TrackerTab.SETTINGS -> SettingsScreen(viewModel = settingsViewModel)
            }
        }
        MinimalBottomTabBar(
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it }
        )
    }
}
