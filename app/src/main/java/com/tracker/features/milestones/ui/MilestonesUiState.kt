package com.tracker.features.milestones.ui

import com.tracker.features.milestones.domain.Milestone

data class MilestonesUiState(
    val milestones: List<Milestone> = emptyList(),
    val isLoading: Boolean = true,
    val dialogMilestone: Milestone? = null,
    val isDialogOpen: Boolean = false
)
