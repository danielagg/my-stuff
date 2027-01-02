package com.tracker.app.navigation

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tracker.core.designsystem.theme.TrackerColors
import com.tracker.core.notifications.ScheduledReminder
import com.tracker.features.backup.domain.BackupSerializer
import com.tracker.features.backup.ui.BackupViewModel
import com.tracker.features.backup.ui.ExistingBackupChoiceDialog
import com.tracker.features.backup.ui.OnboardingDialog
import com.tracker.features.backup.ui.RestoreResultDialog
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
    backupViewModel: BackupViewModel,
    pendingDestination: String?,
    onDestinationConsumed: () -> Unit,
    splashVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableStateOf(TrackerTab.DAILY) }
    var moreDestination by rememberSaveable { mutableStateOf(MoreDestination.HUB) }
    var showGroceriesFromMore by rememberSaveable { mutableStateOf(false) }

    val birthdaysState by birthdaysViewModel.uiState.collectAsStateWithLifecycle()
    val groceriesState by groceriesViewModel.uiState.collectAsStateWithLifecycle()
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val settingsLoaded by settingsViewModel.isLoaded.collectAsStateWithLifecycle()
    val backupState by backupViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(pendingDestination) {
        if (pendingDestination == ScheduledReminder.DESTINATION_SETTINGS) {
            selectedTab = TrackerTab.MORE
            moreDestination = MoreDestination.SETTINGS
            settingsViewModel.markBackupNudgeCompleted()
            onDestinationConsumed()
        }
    }

    val takeTreePermission: (android.net.Uri) -> Unit = { uri ->
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        }
    }

    val returningFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            takeTreePermission(uri)
            backupViewModel.onReturningUserFolderPicked(uri.toString())
        }
    }

    val backupFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            takeTreePermission(uri)
            backupViewModel.onBackupFolderPicked(uri.toString())
        }
    }

    val exportFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) backupViewModel.onExportFilePicked(uri.toString())
    }

    val importFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) backupViewModel.onImportFilePicked(uri.toString())
    }

    BackHandler(enabled = selectedTab == TrackerTab.MORE && moreDestination != MoreDestination.HUB) {
        moreDestination = MoreDestination.HUB
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrackerColors.Background)
            .statusBarsPadding()
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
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
                        onSelectBackupFolder = { backupFolderLauncher.launch(null) },
                        onDisableAutoBackup = backupViewModel::disableAutoBackup,
                        onExportJson = { exportFileLauncher.launch(BackupSerializer.BACKUP_FILE_NAME) },
                        onImportJson = { importFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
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
            onCompleteRun = groceriesViewModel::completeRun,
            onDismiss = { showGroceriesFromMore = false }
        )
    }

    if (!splashVisible && settingsLoaded && !settings.hasCompletedOnboarding) {
        OnboardingDialog(
            onStartFresh = backupViewModel::completeOnboardingFresh,
            onPickBackupFolder = { returningFolderLauncher.launch(null) },
            onPickBackupFile = { importFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
        )
    }

    backupState.pendingExistingBackup?.let { pending ->
        ExistingBackupChoiceDialog(
            pending = pending,
            onRestore = backupViewModel::confirmRestorePendingFolder,
            onOverwrite = backupViewModel::confirmOverwritePendingFolder,
            onDismiss = backupViewModel::dismissPendingFolder
        )
    }

    backupState.operationResult?.let { result ->
        RestoreResultDialog(
            result = result,
            onDismiss = backupViewModel::dismissResult
        )
    }
}
