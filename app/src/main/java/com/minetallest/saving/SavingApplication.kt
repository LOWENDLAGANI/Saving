package com.minetallest.saving

import android.app.Application
import android.content.Context
import com.minetallest.saving.data.local.SavingDatabase
import com.minetallest.saving.data.preferences.SettingsRepository
import com.minetallest.saving.data.repository.RoomSavingsRepository
import com.minetallest.saving.data.repository.SavingsRepository
import com.minetallest.saving.domain.AppClock
import com.minetallest.saving.domain.SystemAppClock
import com.minetallest.saving.domain.reminders.ReminderScheduler
import com.minetallest.saving.reminders.WorkManagerReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SavingApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            val settings = container.settingsRepository.settings.first()
            if (settings.remindersEnabled) {
                container.reminderScheduler.reschedule(settings)
            }
        }
    }

    companion object {
        val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}

/** Manual dependency container. One database and one repository for the whole app. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val clock: AppClock = SystemAppClock()
    private val database: SavingDatabase = SavingDatabase.build(appContext)
    val settingsRepository: SettingsRepository = SettingsRepository(appContext)
    val savingsRepository: SavingsRepository = RoomSavingsRepository(database, clock)
    val reminderScheduler: ReminderScheduler = WorkManagerReminderScheduler(appContext, clock)
}
