package com.tracker2027.core.time

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

interface Clock {
    fun today(): LocalDate
    fun now(): LocalDateTime
    fun zoneId(): ZoneId
}

class SystemClock : Clock {
    override fun today(): LocalDate = LocalDate.now()
    override fun now(): LocalDateTime = LocalDateTime.now()
    override fun zoneId(): ZoneId = ZoneId.systemDefault()
}
