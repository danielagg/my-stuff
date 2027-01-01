package com.tracker.features.backup.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracker.features.backup.data.BackupCoordinator
import com.tracker.features.backup.domain.BackupOperationResult
import com.tracker.features.backup.domain.FolderConnectOutcome
import com.tracker.features.settings.domain.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BackupUiState(
    val isWorking: Boolean = false,
    val pendingExistingBackup: FolderConnectOutcome.ExistingBackupFound? = null,
    val operationResult: BackupOperationResult? = null
)

class BackupViewModel(
    private val coordinator: BackupCoordinator,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    fun completeOnboardingFresh() {
        viewModelScope.launch {
            settingsRepository.markOnboardingCompleted()
        }
    }

    fun onReturningUserFolderPicked(treeUriString: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true) }
            val result = coordinator.restoreFromFolder(treeUriString)
            _uiState.update { it.copy(isWorking = false, operationResult = result) }
        }
    }

    fun onBackupFolderPicked(treeUriString: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true) }
            when (val outcome = coordinator.connectFolder(treeUriString)) {
                is FolderConnectOutcome.ConnectedAndSynced -> _uiState.update {
                    it.copy(
                        isWorking = false,
                        operationResult = BackupOperationResult.Saved(
                            "Auto-backup enabled for ${outcome.folderLabel}."
                        )
                    )
                }
                is FolderConnectOutcome.ExistingBackupFound -> _uiState.update {
                    it.copy(isWorking = false, pendingExistingBackup = outcome)
                }
                is FolderConnectOutcome.Failure -> _uiState.update {
                    it.copy(
                        isWorking = false,
                        operationResult = BackupOperationResult.Failure(outcome.reason)
                    )
                }
            }
        }
    }

    fun confirmRestorePendingFolder() {
        val pending = _uiState.value.pendingExistingBackup ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, pendingExistingBackup = null) }
            val result = coordinator.restoreFromConnectedFolder(
                treeUriString = pending.treeUri,
                folderLabel = pending.folderLabel,
                rawJson = pending.rawJson
            )
            _uiState.update { it.copy(isWorking = false, operationResult = result) }
        }
    }

    fun confirmOverwritePendingFolder() {
        val pending = _uiState.value.pendingExistingBackup ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, pendingExistingBackup = null) }
            val result = coordinator.overwriteConnectedFolder(
                treeUriString = pending.treeUri,
                folderLabel = pending.folderLabel
            )
            _uiState.update { it.copy(isWorking = false, operationResult = result) }
        }
    }

    fun dismissPendingFolder() {
        _uiState.update { it.copy(pendingExistingBackup = null) }
    }

    fun onExportFilePicked(uriString: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true) }
            val result = coordinator.exportToDocumentUri(uriString)
            _uiState.update { it.copy(isWorking = false, operationResult = result) }
        }
    }

    fun onImportFilePicked(uriString: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true) }
            val result = coordinator.restoreFromDocumentUri(uriString)
            _uiState.update { it.copy(isWorking = false, operationResult = result) }
        }
    }

    fun disableAutoBackup() {
        viewModelScope.launch {
            coordinator.disableAutoBackup()
        }
    }

    fun dismissResult() {
        _uiState.update { it.copy(operationResult = null) }
    }
}
