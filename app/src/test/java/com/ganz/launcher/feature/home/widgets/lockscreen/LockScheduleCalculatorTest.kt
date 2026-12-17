package com.ganz.launcher.feature.home.widgets.lockscreen

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class LockScheduleCalculatorTest {

    private fun epochFor(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun computeNextTarget_rollsOverMidnightFor2310To0120() {
        val now = epochFor(2026, Calendar.DECEMBER, 17, 23, 10, 0)
        val result = LockScheduleCalculator.computeNextTarget(
            targetHour = 1,
            targetMinute = 20,
            nowMillis = now
        )

        assertTrue(result.isTomorrow)
        assertEquals(1, result.targetHour)
        assertEquals(20, result.targetMinute)
        // 2 hours 10 minutes = 130 minutes = 7,800,000 ms
        assertEquals(130L * 60_000L, result.remainingMillis)
        assertEquals("02:10:00", LockScheduleCalculator.formatCountdownDigital(result.remainingMillis))
        assertEquals("2 jam 10 menit", LockScheduleCalculator.formatDurationIndonesian(result.remainingMillis))
    }

    @Test
    fun computeNextTarget_staysSameDayWhenTargetIsLaterToday() {
        val now = epochFor(2026, Calendar.DECEMBER, 17, 23, 10, 0)
        val result = LockScheduleCalculator.computeNextTarget(
            targetHour = 23,
            targetMinute = 45,
            nowMillis = now
        )

        assertFalse(result.isTomorrow)
        assertEquals(35L * 60_000L, result.remainingMillis)
        assertEquals("35:00", LockScheduleCalculator.formatCountdownDigital(result.remainingMillis))
        assertEquals("35 menit", LockScheduleCalculator.formatDurationIndonesian(result.remainingMillis))
    }

    @Test
    fun computeProgress_returnsClampedFraction() {
        assertEquals(0f, LockScheduleCalculator.computeProgress(10_000L, 10_000L), 0.001f)
        assertEquals(0.5f, LockScheduleCalculator.computeProgress(5_000L, 10_000L), 0.001f)
        assertEquals(1f, LockScheduleCalculator.computeProgress(0L, 10_000L), 0.001f)
    }
}
