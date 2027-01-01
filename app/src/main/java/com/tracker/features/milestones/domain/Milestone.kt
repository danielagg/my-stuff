package com.tracker.features.milestones.domain

data class Milestone(
    val id: String,
    val title: String,
    val targetLabel: String = "",
    val progress: MilestoneProgress,
    val sortOrder: Int = 0
)
