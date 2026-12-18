package com.minetallest.saving.domain

import java.time.LocalDate
import java.time.ZoneId

/** Time source. Injected so tests can fix dates and time zones. */
interface AppClock {
    fun today(): LocalDate
    fun nowMillis(): Long
    fun zone(): ZoneId
}

class SystemAppClock : AppClock {
    override fun today(): LocalDate = LocalDate.now(zone())
    override fun nowMillis(): Long = System.currentTimeMillis()
    override fun zone(): ZoneId = ZoneId.systemDefault()
}
