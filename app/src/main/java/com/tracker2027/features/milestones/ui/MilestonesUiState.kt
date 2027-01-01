package com.tracker2027.features.milestones.ui

import com.tracker2027.features.milestones.domain.Milestone

data class MilestonesUiState(
    val milestones: List<Milestone> = emptyList(),
    val isLoading: Boolean = true,
    val dialogMilestone: Milestone? = null,
    val isDialogOpen: Boolean = false
)
