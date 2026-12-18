package com.minetallest.saving.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.minetallest.saving.domain.model.Settings
import com.minetallest.saving.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.Currency
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "saving_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val onboardingComplete = booleanPreferencesKey("onboarding_complete")
        val currencyCode = stringPreferencesKey("currency_code")
        val themeMode = stringPreferencesKey("theme_mode")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val remindersEnabled = booleanPreferencesKey("reminders_enabled")
        val reminderDayOfWeek = intPreferencesKey("reminder_day_of_week")
        val reminderHour = intPreferencesKey("reminder_hour")
        val reminderMinute = intPreferencesKey("reminder_minute")
        val appLockEnabled = booleanPreferencesKey("app_lock_enabled")
    }

    private val defaultCurrency: String = defaultCurrencyCode()

    val settings: Flow<Settings> = context.dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            Settings(
                onboardingComplete = prefs[Keys.onboardingComplete] ?: false,
                currencyCode = prefs[Keys.currencyCode] ?: defaultCurrency,
                themeMode = prefs[Keys.themeMode]?.let { name ->
                    ThemeMode.entries.firstOrNull { it.name == name }
                } ?: ThemeMode.SYSTEM,
                dynamicColor = prefs[Keys.dynamicColor] ?: true,
                remindersEnabled = prefs[Keys.remindersEnabled] ?: false,
                reminderDayOfWeek = prefs[Keys.reminderDayOfWeek] ?: 7,
                reminderHour = prefs[Keys.reminderHour] ?: 9,
                reminderMinute = prefs[Keys.reminderMinute] ?: 0,
                appLockEnabled = prefs[Keys.appLockEnabled] ?: false,
            )
        }

    suspend fun setOnboardingComplete(value: Boolean) {
        context.dataStore.edit { it[Keys.onboardingComplete] = value }
    }

    suspend fun setCurrencyCode(code: String) {
        context.dataStore.edit { it[Keys.currencyCode] = code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.themeMode] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.dynamicColor] = enabled }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.remindersEnabled] = enabled }
    }

    suspend fun setReminderDayOfWeek(day: Int) {
        context.dataStore.edit { it[Keys.reminderDayOfWeek] = day }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.reminderHour] = hour
            it[Keys.reminderMinute] = minute
        }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.appLockEnabled] = enabled }
    }

    /** Resets every setting to its default. */
    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }

    companion object {
        fun defaultCurrencyCode(): String =
            try {
                Currency.getInstance(Locale.getDefault())?.currencyCode ?: "USD"
            } catch (_: Exception) {
                "USD"
            }
    }
}
