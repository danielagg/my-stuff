package com.tracker.features.backup.data

import com.tracker.core.time.Clock
import com.tracker.features.backup.domain.BackupFileGateway
import com.tracker.features.backup.domain.BackupOperationResult
import com.tracker.features.backup.domain.BackupParseResult
import com.tracker.features.backup.domain.BackupParser
import com.tracker.features.backup.domain.BackupSerializer
import com.tracker.features.backup.domain.FolderConnectOutcome
import com.tracker.features.birthdays.domain.BirthdayRepository
import com.tracker.features.daily.domain.DailyRepository
import com.tracker.features.groceries.domain.GroceryRepository
import com.tracker.features.milestones.domain.MilestoneRepository
import com.tracker.features.monthly.domain.MonthlyRepository
import com.tracker.features.settings.domain.SettingsRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class BackupCoordinator(
    private val dailyRepository: DailyRepository,
    private val monthlyRepository: MonthlyRepository,
    private val milestoneRepository: MilestoneRepository,
    private val groceryRepository: GroceryRepository,
    private val birthdayRepository: BirthdayRepository,
    private val settingsRepository: SettingsRepository,
    private val fileGateway: BackupFileGateway,
    private val clock: Clock,
    private val onSyncReminders: suspend () -> Unit = {}
) {
    private val syncMutex = Mutex()
    private val snapshotStore = BackupSnapshotStore(
        dailyRepository = dailyRepository,
        monthlyRepository = monthlyRepository,
        milestoneRepository = milestoneRepository,
        groceryRepository = groceryRepository,
        birthdayRepository = birthdayRepository,
        settingsRepository = settingsRepository
    )

    suspend fun exportJson(): String =
        BackupSerializer.encode(snapshotStore.readSnapshot(), nowIso())

    suspend fun exportToDocumentUri(uriString: String): BackupOperationResult {
        val result = fileGateway.writeToDocumentUri(uriString, exportJson())
        return result.fold(
            onSuccess = { BackupOperationResult.Saved("Backup exported successfully.") },
            onFailure = { BackupOperationResult.Failure(it.message ?: "Could not export backup.") }
        )
    }

    suspend fun restoreFromDocumentUri(uriString: String): BackupOperationResult {
        val rawJson = fileGateway.readFromDocumentUri(uriString).getOrElse {
            return BackupOperationResult.Failure(it.message ?: "Could not read backup file.")
        }
        return when (val parsed = BackupParser.parse(rawJson)) {
            is BackupParseResult.InvalidFile -> BackupOperationResult.Failure(parsed.reason)
            is BackupParseResult.Parsed -> {
                val summary = snapshotStore.applySnapshot(parsed.snapshot)
                settingsRepository.markOnboardingCompleted()
                onSyncReminders()
                BackupOperationResult.Restored(summary, parsed.warnings, preservedOriginalCopy = false)
            }
        }
    }

    suspend fun restoreFromFolder(treeUriString: String): BackupOperationResult {
        val folderLabel = fileGateway.resolveFolderLabel(treeUriString)
        val existingJson = fileGateway.findBackupInTree(treeUriString)
            ?: return BackupOperationResult.Failure(
                "No ${BackupSerializer.BACKUP_FILE_NAME} found in $folderLabel."
            )
        return restoreFromConnectedFolder(treeUriString, folderLabel, existingJson)
    }

    suspend fun connectFolder(treeUriString: String): FolderConnectOutcome {
        val folderLabel = fileGateway.resolveFolderLabel(treeUriString)
        val existingJson = fileGateway.findBackupInTree(treeUriString)
        if (existingJson != null) {
            return FolderConnectOutcome.ExistingBackupFound(treeUriString, folderLabel, existingJson)
        }

        val writeResult = syncMutex.withLock {
            fileGateway.writeBackupInTree(treeUriString, BackupSerializer.BACKUP_FILE_NAME, exportJson())
        }
        return writeResult.fold(
            onSuccess = {
                settingsRepository.setBackupFolder(treeUriString, folderLabel)
                settingsRepository.recordLastBackup(nowEpochMillis())
                settingsRepository.markOnboardingCompleted()
                onSyncReminders()
                FolderConnectOutcome.ConnectedAndSynced(folderLabel)
            },
            onFailure = { FolderConnectOutcome.Failure(it.message ?: "Could not write to selected folder.") }
        )
    }

    suspend fun restoreFromConnectedFolder(
        treeUriString: String,
        folderLabel: String,
        rawJson: String
    ): BackupOperationResult {
        val parsed = when (val result = BackupParser.parse(rawJson)) {
            is BackupParseResult.InvalidFile -> return BackupOperationResult.Failure(result.reason)
            is BackupParseResult.Parsed -> result
        }

        var preservedOriginalCopy = false
        if (parsed.warnings.isNotEmpty()) {
            val preservedFileName = "my-stuff-backup-preserved-${clock.today()}.json"
            val preserveResult = syncMutex.withLock {
                fileGateway.writeBackupInTree(treeUriString, preservedFileName, rawJson)
            }
            if (preserveResult.isFailure) {
                return BackupOperationResult.Failure(
                    preserveResult.exceptionOrNull()?.message
                        ?: "Could not preserve a copy of the original backup."
                )
            }
            preservedOriginalCopy = true
        }

        val summary = snapshotStore.applySnapshot(parsed.snapshot)
        settingsRepository.setBackupFolder(treeUriString, folderLabel)
        settingsRepository.markOnboardingCompleted()
        syncMutex.withLock {
            fileGateway.writeBackupInTree(treeUriString, BackupSerializer.BACKUP_FILE_NAME, exportJson())
        }
        settingsRepository.recordLastBackup(nowEpochMillis())
        onSyncReminders()

        return BackupOperationResult.Restored(summary, parsed.warnings, preservedOriginalCopy)
    }

    suspend fun overwriteConnectedFolder(
        treeUriString: String,
        folderLabel: String
    ): BackupOperationResult {
        val writeResult = syncMutex.withLock {
            fileGateway.writeBackupInTree(treeUriString, BackupSerializer.BACKUP_FILE_NAME, exportJson())
        }
        return writeResult.fold(
            onSuccess = {
                settingsRepository.setBackupFolder(treeUriString, folderLabel)
                settingsRepository.recordLastBackup(nowEpochMillis())
                settingsRepository.markOnboardingCompleted()
                onSyncReminders()
                BackupOperationResult.Saved("Auto-backup enabled for $folderLabel.")
            },
            onFailure = { BackupOperationResult.Failure(it.message ?: "Could not overwrite backup file.") }
        )
    }

    suspend fun disableAutoBackup() {
        settingsRepository.setBackupFolder(uri = null, label = null)
    }

    suspend fun onDataMutated() {
        val before = settingsRepository.getSettings()
        if (before.backupNudgeFirstDataEpochMillis == null) {
            settingsRepository.recordFirstDataTimestampIfUnset(nowEpochMillis())
            onSyncReminders()
        }
        val current = settingsRepository.getSettings()
        val folderUri = current.backupFolderUri
        if (current.isAutoBackupEnabled && folderUri != null) {
            syncToConfiguredFolder(folderUri)
        }
    }

    suspend fun hasAnyUserData(): Boolean = snapshotStore.hasAnyUserData()

    private suspend fun syncToConfiguredFolder(treeUriString: String) {
        syncMutex.withLock {
            val result = fileGateway.writeBackupInTree(
                treeUriString = treeUriString,
                fileName = BackupSerializer.BACKUP_FILE_NAME,
                content = exportJson()
            )
            if (result.isSuccess) {
                settingsRepository.recordLastBackup(nowEpochMillis())
            }
        }
    }

    private fun nowEpochMillis(): Long =
        clock.now().atZone(clock.zoneId()).toInstant().toEpochMilli()

    private fun nowIso(): String =
        clock.now().atZone(clock.zoneId()).toOffsetDateTime().toString()
}
