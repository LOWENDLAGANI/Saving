package com.minetallest.saving.domain.reminders

import com.minetallest.saving.domain.model.Settings

/** Schedules the single optional weekly reminder. */
interface ReminderScheduler {
    fun reschedule(settings: Settings)
    fun cancel()
}
