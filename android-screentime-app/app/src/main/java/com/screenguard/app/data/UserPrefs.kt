package com.screenguard.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "screenguard_prefs")

/**
 * Snapshot of the baseline-week and streak progression.
 *
 * - During the first 7 tracked days, [baselineMaxMillis] records the worst
 *   (highest) single-day usage seen, and [baselineComplete] flips to true on day 7.
 * - From day 8 onward, [streakCount] / [streakTargetMillis] implement the
 *   "beat your last target or the streak resets" gamification loop.
 */
data class StreakState(
    val baselineDayCount: Int = 0,
    val baselineComplete: Boolean = false,
    val baselineMaxMillis: Long = 0L,
    val streakCount: Int = 0,
    val streakTargetMillis: Long = -1L,
    val lastProcessedDate: String? = null,
    val reminderEnabled: Boolean = true
)

class UserPrefs(private val context: Context) {

    private object Keys {
        val BASELINE_DAY_COUNT = intPreferencesKey("baseline_day_count")
        val BASELINE_COMPLETE = booleanPreferencesKey("baseline_complete")
        val BASELINE_MAX = longPreferencesKey("baseline_max")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val STREAK_TARGET = longPreferencesKey("streak_target")
        val LAST_PROCESSED_DATE = stringPreferencesKey("last_processed_date")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
    }

    val state: Flow<StreakState> = context.dataStore.data.map { prefs ->
        StreakState(
            baselineDayCount = prefs[Keys.BASELINE_DAY_COUNT] ?: 0,
            baselineComplete = prefs[Keys.BASELINE_COMPLETE] ?: false,
            baselineMaxMillis = prefs[Keys.BASELINE_MAX] ?: 0L,
            streakCount = prefs[Keys.STREAK_COUNT] ?: 0,
            streakTargetMillis = prefs[Keys.STREAK_TARGET] ?: -1L,
            lastProcessedDate = prefs[Keys.LAST_PROCESSED_DATE],
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true
        )
    }

    suspend fun update(transform: (StreakState) -> StreakState) {
        context.dataStore.edit { prefs ->
            val current = StreakState(
                baselineDayCount = prefs[Keys.BASELINE_DAY_COUNT] ?: 0,
                baselineComplete = prefs[Keys.BASELINE_COMPLETE] ?: false,
                baselineMaxMillis = prefs[Keys.BASELINE_MAX] ?: 0L,
                streakCount = prefs[Keys.STREAK_COUNT] ?: 0,
                streakTargetMillis = prefs[Keys.STREAK_TARGET] ?: -1L,
                lastProcessedDate = prefs[Keys.LAST_PROCESSED_DATE],
                reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true
            )
            val updated = transform(current)

            prefs[Keys.BASELINE_DAY_COUNT] = updated.baselineDayCount
            prefs[Keys.BASELINE_COMPLETE] = updated.baselineComplete
            prefs[Keys.BASELINE_MAX] = updated.baselineMaxMillis
            prefs[Keys.STREAK_COUNT] = updated.streakCount
            prefs[Keys.STREAK_TARGET] = updated.streakTargetMillis
            prefs[Keys.REMINDER_ENABLED] = updated.reminderEnabled
            updated.lastProcessedDate?.let { prefs[Keys.LAST_PROCESSED_DATE] = it }
        }
    }
}
