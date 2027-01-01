package com.tracker2027.features.milestones.data

import com.tracker2027.features.milestones.domain.Milestone
import com.tracker2027.features.milestones.domain.MilestoneProgress
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MilestoneStoreDto(
    val milestones: List<MilestoneDto> = emptyList()
)

@Serializable
data class MilestoneDto(
    val id: String,
    val title: String,
    val targetLabel: String = "",
    val progress: MilestoneProgressDto,
    val sortOrder: Int = 0
)

@Serializable
sealed interface MilestoneProgressDto {
    @Serializable
    @SerialName("count")
    data class Count(
        val current: Int,
        val target: Int,
        val unit: String = ""
    ) : MilestoneProgressDto

    @Serializable
    @SerialName("percent")
    data class Percent(
        val value: Int
    ) : MilestoneProgressDto
}

internal fun MilestoneDto.toDomain(): Milestone = Milestone(
    id = id,
    title = title,
    targetLabel = targetLabel,
    progress = when (progress) {
        is MilestoneProgressDto.Count -> MilestoneProgress.Count(
            current = progress.current,
            target = progress.target,
            unit = progress.unit
        )
        is MilestoneProgressDto.Percent -> MilestoneProgress.Percent(
            value = progress.value
        )
    },
    sortOrder = sortOrder
)

internal fun Milestone.toDto(): MilestoneDto = MilestoneDto(
    id = id,
    title = title,
    targetLabel = targetLabel,
    progress = when (val p = progress) {
        is MilestoneProgress.Count -> MilestoneProgressDto.Count(
            current = p.current,
            target = p.target,
            unit = p.unit
        )
        is MilestoneProgress.Percent -> MilestoneProgressDto.Percent(
            value = p.value
        )
    },
    sortOrder = sortOrder
)
