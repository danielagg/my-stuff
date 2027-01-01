package com.tracker.features.birthdays.domain

import kotlinx.coroutines.flow.Flow

interface BirthdayRepository {
    fun observeBirthdays(): Flow<List<Birthday>>
    suspend fun getBirthdays(): List<Birthday>
    suspend fun addBirthday(name: String, month: Int, day: Int, birthYear: Int?): Birthday
    suspend fun updateBirthday(birthday: Birthday)
    suspend fun deleteBirthday(id: String)
    suspend fun replaceAll(birthdays: List<Birthday>)
}
