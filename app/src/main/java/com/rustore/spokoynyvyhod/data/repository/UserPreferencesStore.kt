package com.rustore.spokoynyvyhod.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rustore.spokoynyvyhod.domain.AppTheme
import com.rustore.spokoynyvyhod.domain.ReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("user_prefs")

class UserPreferencesStore(private val context: Context) {
    private object Keys {
        val onboardingDone = booleanPreferencesKey("onboarding_done")
        val theme = stringPreferencesKey("theme")
        val reminderEnabled = booleanPreferencesKey("reminder_enabled")
        val reminderHour = intPreferencesKey("reminder_hour")
        val reminderMinute = intPreferencesKey("reminder_minute")
        val beforeExit = booleanPreferencesKey("before_exit")
    }

    val onboardingDone: Flow<Boolean> = context.dataStore.data.map { it[Keys.onboardingDone] ?: false }
    val theme: Flow<AppTheme> = context.dataStore.data.map { AppTheme.valueOf(it[Keys.theme] ?: AppTheme.SYSTEM.name) }
    val reminder: Flow<ReminderSettings> = context.dataStore.data.map {
        ReminderSettings(
            enabled = it[Keys.reminderEnabled] ?: false,
            hour = it[Keys.reminderHour] ?: 8,
            minute = it[Keys.reminderMinute] ?: 0,
            beforeExitReminder = it[Keys.beforeExit] ?: false
        )
    }

    suspend fun setOnboardingDone(done: Boolean) = context.dataStore.edit { it[Keys.onboardingDone] = done }
    suspend fun setTheme(theme: AppTheme) = context.dataStore.edit { it[Keys.theme] = theme.name }
    suspend fun setReminder(settings: ReminderSettings) = context.dataStore.edit {
        it[Keys.reminderEnabled] = settings.enabled
        it[Keys.reminderHour] = settings.hour
        it[Keys.reminderMinute] = settings.minute
        it[Keys.beforeExit] = settings.beforeExitReminder
    }
}
