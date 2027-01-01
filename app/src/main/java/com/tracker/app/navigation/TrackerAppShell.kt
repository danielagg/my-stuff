package com.tracker.app.navigation

import androidx.activity.compose.BackHandler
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.features.birthdays.ui.BirthdaysScreen
import com.tracker.features.birthdays.ui.BirthdaysViewModel
import com.tracker.features.daily.ui.DailyScreen
import com.tracker.features.daily.ui.DailyViewModel
import com.tracker.features.groceries.ui.GroceriesViewModel
import com.tracker.features.groceries.ui.GroceryStoreDialog
import com.tracker.features.milestones.ui.MilestonesScreen
import com.tracker.features.milestones.ui.MilestonesViewModel
import com.tracker.features.monthly.ui.MonthlyScreen
import com.tracker.features.monthly.ui.MonthlyViewModel
import com.tracker.features.settings.ui.SettingsScreen
import com.tracker.features.settings.ui.SettingsViewModel

private enum class MoreDestination { HUB, BIRTHDAYS, SETTINGS }

@Composable
fun TrackerAppShell(
    dailyViewModel: DailyViewModel,
    groceriesViewModel: GroceriesViewModel,
    monthlyViewModel: MonthlyViewModel,
    milestonesViewModel: MilestonesViewModel,
    birthdaysViewModel: BirthdaysViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(TrackerTab.DAILY) }
    var moreDestination by rememberSaveable { mutableStateOf(MoreDestination.HUB) }
    var showGroceriesFromMore by rememberSaveable { mutableStateOf(false) }

    val birthdaysState by birthdaysViewModel.uiState.collectAsStateWithLifecycle()
    val groceriesState by groceriesViewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = selectedTab == TrackerTab.MORE && moreDestination != MoreDestination.HUB) {
        moreDestination = MoreDestination.HUB
    }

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
                TrackerTab.MORE -> when (moreDestination) {
                    MoreDestination.HUB -> MoreScreen(
                        birthdaysState = birthdaysState,
                        groceriesState = groceriesState,
                        onOpenBirthdays = { moreDestination = MoreDestination.BIRTHDAYS },
                        onOpenGroceries = { showGroceriesFromMore = true },
                        onOpenSettings = { moreDestination = MoreDestination.SETTINGS }
                    )
                    MoreDestination.BIRTHDAYS -> BirthdaysScreen(
                        viewModel = birthdaysViewModel,
                        onBack = { moreDestination = MoreDestination.HUB }
                    )
                    MoreDestination.SETTINGS -> SettingsScreen(
                        viewModel = settingsViewModel,
                        onBack = { moreDestination = MoreDestination.HUB }
                    )
                }
            }
        }
        MinimalBottomTabBar(
            selectedTab = selectedTab,
            onSelectTab = { nextTab ->
                if (nextTab == TrackerTab.MORE && selectedTab == TrackerTab.MORE) {
                    moreDestination = MoreDestination.HUB
                }
                selectedTab = nextTab
            }
        )
    }

    if (showGroceriesFromMore) {
        GroceryStoreDialog(
            uiState = groceriesState,
            onAddItem = groceriesViewModel::addItem,
            onToggleItem = groceriesViewModel::toggleItem,
            onDeleteItem = groceriesViewModel::deleteItem,
            onReorder = groceriesViewModel::reorder,
            onDismiss = { showGroceriesFromMore = false }
        )
    }
}
