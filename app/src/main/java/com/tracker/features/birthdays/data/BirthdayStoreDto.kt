package com.tracker.features.birthdays.data

import com.tracker.features.birthdays.domain.Birthday
import kotlinx.serialization.Serializable

@Serializable
data class BirthdayStoreDto(
    val birthdays: List<BirthdayDto> = emptyList()
)

@Serializable
data class BirthdayDto(
    val id: String,
    val name: String,
    val month: Int,
    val day: Int,
    val birthYear: Int? = null
)

internal fun BirthdayDto.toDomain(): Birthday = Birthday(
    id = id,
    name = name,
    month = month,
    day = day,
    birthYear = birthYear
)

internal fun Birthday.toDto(): BirthdayDto = BirthdayDto(
    id = id,
    name = name,
    month = month,
    day = day,
    birthYear = birthYear
)
