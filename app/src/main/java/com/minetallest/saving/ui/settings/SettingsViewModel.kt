package com.minetallest.saving.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.minetallest.saving.SavingApplication
import com.minetallest.saving.data.preferences.SettingsRepository
import com.minetallest.saving.data.repository.SavingsRepository
import com.minetallest.saving.domain.model.Settings
import com.minetallest.saving.domain.model.ThemeMode
import com.minetallest.saving.domain.reminders.ReminderScheduler
import com.minetallest.saving.reminders.ReminderNotifications
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val appContext: Context,
    private val settingsRepository: SettingsRepository,
    private val savingsRepository: SavingsRepository,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {

    val settings: StateFlow<Settings?> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val goalsCount: StateFlow<Int> = savingsRepository.goalsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun completeOnboarding() {
        viewModelScope.launch { settingsRepository.setOnboardingComplete(true) }
    }

    fun setCurrency(code: String) {
        viewModelScope.launch {
            if (goalsCount.value == 0) settingsRepository.setCurrencyCode(code)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDynamicColor(enabled) }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRemindersEnabled(enabled)
            if (enabled) {
                reminderScheduler.reschedule(settingsRepository.settings.first())
            } else {
                reminderScheduler.cancel()
            }
        }
    }

    fun setReminderDay(day: Int) {
        viewModelScope.launch {
            settingsRepository.setReminderDayOfWeek(day)
            val current = settingsRepository.settings.first()
            if (current.remindersEnabled) reminderScheduler.reschedule(current)
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setReminderTime(hour, minute)
            val current = settingsRepository.settings.first()
            if (current.remindersEnabled) reminderScheduler.reschedule(current)
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAppLockEnabled(enabled) }
    }

    /** Deletes goals, entries, and settings, then cancels all reminders. */
    fun deleteAllData() {
        viewModelScope.launch {
            reminderScheduler.cancel()
            ReminderNotifications.cancelAll(appContext)
            savingsRepository.deleteAll()
            settingsRepository.clearAll()
        }
    }

    companion object {
        fun factory(app: SavingApplication): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SettingsViewModel(
                    appContext = app.applicationContext,
                    settingsRepository = app.container.settingsRepository,
                    savingsRepository = app.container.savingsRepository,
                    reminderScheduler = app.container.reminderScheduler,
                )
            }
        }
    }
}
