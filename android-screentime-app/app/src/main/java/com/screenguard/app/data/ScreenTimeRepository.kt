package com.screenguard.app.data

import android.content.Context
import com.screenguard.app.gamification.StreakEngine
import com.screenguard.app.tracking.UsageStatsHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScreenTimeRepository(private val context: Context) {

    private val dao = AppDatabase.getInstance(context).dailyUsageDao()
    private val prefs = UserPrefs(context)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    val streakState: Flow<StreakState> = prefs.state
    val recentHistory: Flow<List<DailyUsageEntity>> = dao.recent(7)

    /** Live usage for the current, not-yet-complete day. */
    fun todayUsageMillis(): Long {
        val now = System.currentTimeMillis()
        val start = UsageStatsHelper.startOfDay(now)
        return UsageStatsHelper.usageForDay(context, start, now)
    }

    /**
     * Processes every fully-completed day since the last processed date (up to
     * yesterday), feeding each day's total usage through [StreakEngine] and
     * persisting both the history row and the updated streak state.
     */
    suspend fun syncCompletedDays() {
        val current = prefs.state.first()
        val todayStart = UsageStatsHelper.startOfDay(System.currentTimeMillis())
        val yesterday = todayStart - DAY_MILLIS

        var cursorStart = current.lastProcessedDate
            ?.let { dateFormat.parse(it)!!.time + DAY_MILLIS }
            ?: yesterday

        var state = current
        while (cursorStart <= yesterday) {
            val cursorEnd = cursorStart + DAY_MILLIS
            val usage = UsageStatsHelper.usageForDay(context, cursorStart, cursorEnd)
            val dateStr = dateFormat.format(Date(cursorStart))

            state = StreakEngine.processDay(usage, state).copy(lastProcessedDate = dateStr)
            dao.upsert(DailyUsageEntity(date = dateStr, usageMillis = usage, streakAfterDay = state.streakCount))

            cursorStart += DAY_MILLIS
        }

        if (state != current) {
            prefs.update { state }
        }
    }

    companion object {
        const val DAY_MILLIS = 24 * 60 * 60 * 1000L
    }
}
