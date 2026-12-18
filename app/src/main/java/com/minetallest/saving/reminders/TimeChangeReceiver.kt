package com.minetallest.saving.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.minetallest.saving.SavingApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Reschedules the reminder when the phone time or time zone changes. */
class TimeChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val app = context.applicationContext as? SavingApplication ?: return
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val settings = app.container.settingsRepository.settings.first()
                if (settings.remindersEnabled) {
                    app.container.reminderScheduler.reschedule(settings)
                } else {
                    app.container.reminderScheduler.cancel()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
