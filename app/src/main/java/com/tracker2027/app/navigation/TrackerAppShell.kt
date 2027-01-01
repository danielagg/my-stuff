package com.tracker2027.app.navigation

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
import com.tracker2027.core.designsystem.theme.TrackerColors
import com.tracker2027.features.daily.ui.DailyScreen
import com.tracker2027.features.daily.ui.DailyViewModel
import com.tracker2027.features.milestones.ui.MilestonesScreen
import com.tracker2027.features.milestones.ui.MilestonesViewModel
import com.tracker2027.features.monthly.ui.MonthlyScreen
import com.tracker2027.features.monthly.ui.MonthlyViewModel

@Composable
fun TrackerAppShell(
    dailyViewModel: DailyViewModel,
    monthlyViewModel: MonthlyViewModel,
    milestonesViewModel: MilestonesViewModel,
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
                TrackerTab.DAILY -> DailyScreen(viewModel = dailyViewModel)
                TrackerTab.MONTHS -> MonthlyScreen(viewModel = monthlyViewModel)
                TrackerTab.MILESTONES -> MilestonesScreen(viewModel = milestonesViewModel)
            }
        }
        MinimalBottomTabBar(
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it }
        )
    }
}
