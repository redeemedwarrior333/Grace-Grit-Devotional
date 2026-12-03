package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.selahDataStore by preferencesDataStore(name = "selah_offline_prefs")

data class LocalDevotionalPrefs(
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 7,
    val reminderMinute: Int = 0,
    val devotionalStreak: Int = 1,
    val lastReadDate: String = "",
    val offlineModeBannerDismissed: Boolean = false
)

class OfflinePreferencesStore(private val context: Context) {

    private object Keys {
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_READ_DATE = stringPreferencesKey("last_read_date")
        val OFFLINE_BANNER_DISMISSED = booleanPreferencesKey("offline_banner_dismissed")
    }

    val prefsFlow: Flow<LocalDevotionalPrefs> = context.selahDataStore.data.map { prefs ->
        LocalDevotionalPrefs(
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 7,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            devotionalStreak = prefs[Keys.STREAK_DAYS] ?: 1,
            lastReadDate = prefs[Keys.LAST_READ_DATE] ?: "",
            offlineModeBannerDismissed = prefs[Keys.OFFLINE_BANNER_DISMISSED] ?: false
        )
    }

    suspend fun saveReminderSchedule(enabled: Boolean, hour: Int, minute: Int) {
        context.selahDataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
            prefs[Keys.REMINDER_HOUR] = hour
            prefs[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun recordTodayDevotionalRead() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        context.selahDataStore.edit { prefs ->
            val last = prefs[Keys.LAST_READ_DATE] ?: ""
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            if (last != today) {
                prefs[Keys.STREAK_DAYS] = (currentStreak + 1).coerceAtLeast(1)
                prefs[Keys.LAST_READ_DATE] = today
            }
        }
    }
}
