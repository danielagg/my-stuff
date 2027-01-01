package com.tracker2027.features.milestones.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tracker2027.features.milestones.domain.Milestone
import com.tracker2027.features.milestones.domain.MilestoneProgress
import com.tracker2027.features.milestones.domain.MilestoneRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MilestonesViewModel(
    private val repository: MilestoneRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MilestonesUiState())
    val uiState: StateFlow<MilestonesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeMilestones().collect { list ->
                _uiState.update { it.copy(milestones = list, isLoading = false) }
            }
        }
    }

    fun openAddDialog() {
        _uiState.update { it.copy(dialogMilestone = null, isDialogOpen = true) }
    }

    fun openEditDialog(milestone: Milestone) {
        _uiState.update { it.copy(dialogMilestone = milestone, isDialogOpen = true) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(dialogMilestone = null, isDialogOpen = false) }
    }

    fun saveMilestone(
        title: String,
        targetLabel: String,
        progress: MilestoneProgress
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        val editing = _uiState.value.dialogMilestone
        dismissDialog()
        viewModelScope.launch {
            if (editing == null) {
                repository.addMilestone(trimmedTitle, targetLabel.trim(), progress)
            } else {
                repository.updateMilestone(
                    editing.copy(
                        title = trimmedTitle,
                        targetLabel = targetLabel.trim(),
                        progress = progress
                    )
                )
            }
        }
    }

    fun stepProgress(id: String, delta: Int) {
        viewModelScope.launch {
            repository.stepProgress(id, delta)
        }
    }

    fun deleteMilestone(id: String) {
        dismissDialog()
        viewModelScope.launch {
            repository.deleteMilestone(id)
        }
    }

    fun reorder(orderedIds: List<String>) {
        viewModelScope.launch {
            repository.reorder(orderedIds)
        }
    }

    companion object {
        fun factory(repository: MilestoneRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MilestonesViewModel(repository) as T
                }
            }
    }
}
