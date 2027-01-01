package com.tracker.features.backup.domain

import com.tracker.features.birthdays.domain.Birthday
import com.tracker.features.daily.domain.DailyTask
import com.tracker.features.groceries.domain.GroceryItem
import com.tracker.features.milestones.domain.Milestone
import com.tracker.features.monthly.domain.MonthlyTask
import com.tracker.features.settings.domain.AccentColor

data class BackupAppearance(
    val accentColor: AccentColor,
    val widgetTransparencyPercent: Int,
    val widgetGlassEffect: Boolean
)

data class BackupSnapshot(
    val dailyTasks: List<DailyTask>,
    val monthlyTasks: List<MonthlyTask>,
    val milestones: List<Milestone>,
    val groceries: List<GroceryItem>,
    val birthdays: List<Birthday>,
    val appearance: BackupAppearance? = null
)

data class RestoreSummary(
    val dailyCount: Int,
    val monthlyCount: Int,
    val milestonesCount: Int,
    val groceriesCount: Int,
    val birthdaysCount: Int
)

sealed interface BackupParseResult {
    data class Parsed(
        val snapshot: BackupSnapshot,
        val warnings: List<String>,
        val droppedItemsCount: Int
    ) : BackupParseResult

    data class InvalidFile(val reason: String) : BackupParseResult
}

sealed interface BackupOperationResult {
    data class Restored(
        val summary: RestoreSummary,
        val warnings: List<String>,
        val preservedOriginalCopy: Boolean
    ) : BackupOperationResult

    data class Saved(val message: String) : BackupOperationResult

    data class Failure(val reason: String) : BackupOperationResult
}

sealed interface FolderConnectOutcome {
    data class ConnectedAndSynced(val folderLabel: String) : FolderConnectOutcome

    data class ExistingBackupFound(
        val treeUri: String,
        val folderLabel: String,
        val rawJson: String
    ) : FolderConnectOutcome

    data class Failure(val reason: String) : FolderConnectOutcome
}
