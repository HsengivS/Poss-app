package com.screenguard.app.gamification

import com.screenguard.app.data.StreakState

/**
 * Pure state transition for one day's worth of screen-time usage.
 *
 * Phase 1 (days 1-7): build a baseline by recording the worst single-day
 * usage ([StreakState.baselineMaxMillis]).
 *
 * Phase 2 (day 8+): gamified streak.
 *  - With no active streak, today must beat the current target
 *    (the last achieved [StreakState.streakTargetMillis], or the baseline
 *    max if no streak has ever started) to begin a new streak of 1, and
 *    today's usage becomes the new target.
 *  - With an active streak, staying at or under the target extends the
 *    streak by 1 (target stays the same). Going over the target resets the
 *    streak to 0, but the target is kept - the next streak must beat it,
 *    so the bar only gets harder over time.
 */
object StreakEngine {

    fun processDay(usageMillis: Long, state: StreakState): StreakState {
        if (!state.baselineComplete) {
            val newDayCount = state.baselineDayCount + 1
            return state.copy(
                baselineDayCount = newDayCount,
                baselineMaxMillis = maxOf(state.baselineMaxMillis, usageMillis),
                baselineComplete = newDayCount >= 7
            )
        }

        return if (state.streakCount == 0) {
            val target = if (state.streakTargetMillis >= 0) state.streakTargetMillis else state.baselineMaxMillis
            if (usageMillis < target) {
                state.copy(streakCount = 1, streakTargetMillis = usageMillis)
            } else {
                state
            }
        } else {
            if (usageMillis <= state.streakTargetMillis) {
                state.copy(streakCount = state.streakCount + 1)
            } else {
                state.copy(streakCount = 0)
            }
        }
    }
}
