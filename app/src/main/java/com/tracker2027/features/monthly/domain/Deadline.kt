package com.tracker2027.features.monthly.domain

import java.time.LocalDate

sealed interface Deadline {
    data object Vague : Deadline
    data class Exact(val date: LocalDate) : Deadline
}
