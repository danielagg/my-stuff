package com.tracker2027.features.daily.data

import com.tracker2027.features.daily.domain.DailyTask
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class DailyStoreDto(
    val version: Int = 1,
    val tasks: List<DailyTaskDto> = emptyList()
)

@Serializable
data class DailyTaskDto(
    val id: String,
    val title: String,
    val sortOrder: Int,
    val completedOnDate: String? = null
)

internal fun DailyTaskDto.toDomain(): DailyTask = DailyTask(
    id = id,
    title = title,
    sortOrder = sortOrder,
    completedOnDate = completedOnDate?.let { raw ->
        runCatching { LocalDate.parse(raw) }.getOrNull()
    }
)

internal fun DailyTask.toDto(): DailyTaskDto = DailyTaskDto(
    id = id,
    title = title,
    sortOrder = sortOrder,
    completedOnDate = completedOnDate?.toString()
)
