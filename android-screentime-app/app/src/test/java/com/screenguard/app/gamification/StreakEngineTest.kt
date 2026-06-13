package com.screenguard.app.gamification

import com.screenguard.app.data.StreakState
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakEngineTest {

    @Test
    fun `baseline week tracks max usage and completes after 7 days`() {
        var state = StreakState()
        val usages = listOf(100L, 200L, 150L, 300L, 250L, 180L, 120L)
        usages.forEach { state = StreakEngine.processDay(it, state) }

        assertEquals(7, state.baselineDayCount)
        assertEquals(true, state.baselineComplete)
        assertEquals(300L, state.baselineMaxMillis)
        assertEquals(0, state.streakCount)
    }

    @Test
    fun `day 8 below baseline max starts a streak`() {
        var state = StreakState(baselineComplete = true, baselineDayCount = 7, baselineMaxMillis = 300L)
        state = StreakEngine.processDay(250L, state)

        assertEquals(1, state.streakCount)
        assertEquals(250L, state.streakTargetMillis)
    }

    @Test
    fun `day 8 at or above baseline max does not start a streak`() {
        var state = StreakState(baselineComplete = true, baselineDayCount = 7, baselineMaxMillis = 300L)
        state = StreakEngine.processDay(300L, state)

        assertEquals(0, state.streakCount)
        assertEquals(-1L, state.streakTargetMillis)
    }

    @Test
    fun `streak continues while usage stays at or below target`() {
        var state = StreakState(
            baselineComplete = true,
            baselineDayCount = 7,
            baselineMaxMillis = 300L,
            streakCount = 1,
            streakTargetMillis = 250L
        )

        state = StreakEngine.processDay(250L, state)
        assertEquals(2, state.streakCount)

        state = StreakEngine.processDay(200L, state)
        assertEquals(3, state.streakCount)
        assertEquals(250L, state.streakTargetMillis)
    }

    @Test
    fun `streak resets when usage exceeds target, and new streak must beat old target`() {
        var state = StreakState(
            baselineComplete = true,
            baselineDayCount = 7,
            baselineMaxMillis = 300L,
            streakCount = 3,
            streakTargetMillis = 250L
        )

        state = StreakEngine.processDay(260L, state)
        assertEquals(0, state.streakCount)
        assertEquals(250L, state.streakTargetMillis)

        state = StreakEngine.processDay(300L, state)
        assertEquals(0, state.streakCount)

        state = StreakEngine.processDay(240L, state)
        assertEquals(1, state.streakCount)
        assertEquals(240L, state.streakTargetMillis)
    }
}
