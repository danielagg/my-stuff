package com.tracker.features.milestones.domain

import kotlinx.coroutines.flow.Flow

interface MilestoneRepository {
    fun observeMilestones(): Flow<List<Milestone>>
    suspend fun getMilestones(): List<Milestone>
    suspend fun addMilestone(
        title: String,
        targetLabel: String,
        progress: MilestoneProgress
    ): Milestone
    suspend fun updateMilestone(milestone: Milestone)
    suspend fun stepProgress(id: String, delta: Int)
    suspend fun deleteMilestone(id: String)
    suspend fun reorder(orderedIds: List<String>)
    suspend fun replaceAll(milestones: List<Milestone>)
}
