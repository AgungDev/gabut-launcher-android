package com.ganz.launcher.feature.home.widgets.lockscreen

import androidx.compose.runtime.Immutable
import java.util.Calendar
import java.util.Locale

@Immutable
data class ComputedLockTarget(
    val targetEpochMillis: Long,
    val targetHour: Int,
    val targetMinute: Int,
    val remainingMillis: Long,
    val isTomorrow: Boolean
)

/**
 * Pure time & countdown calculations for the scheduled Auto-Lock Screen widget.
 */
object LockScheduleCalculator {

    /**
     * Computes the next occurrence of [targetHour]:[targetMinute] relative to [nowMillis].
     * If the target clock time is already reached or passed today (e.g., now 23:10, target 01:20),
     * it automatically schedules for tomorrow so the countdown is always positive.
     */
    fun computeNextTarget(
        targetHour: Int,
        targetMinute: Int,
        nowMillis: Long
    ): ComputedLockTarget {
        val safeHour = targetHour.coerceIn(0, 23)
        val safeMinute = targetMinute.coerceIn(0, 59)

        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val targetCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, safeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        var isTomorrow = false
        if (targetCal.timeInMillis <= nowCal.timeInMillis) {
            targetCal.add(Calendar.DAY_OF_YEAR, 1)
            isTomorrow = true
        }

        val targetMillis = targetCal.timeInMillis
        val remaining = (targetMillis - nowMillis).coerceAtLeast(0L)

        return ComputedLockTarget(
            targetEpochMillis = targetMillis,
            targetHour = safeHour,
            targetMinute = safeMinute,
            remainingMillis = remaining,
            isTomorrow = isTomorrow
        )
    }

    /**
     * Adds [minutesFromNow] to [nowMillis] and returns the resulting (hour, minute) pair.
     */
    fun addMinutesToClock(nowMillis: Long, minutesFromNow: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.MINUTE, minutesFromNow.coerceAtLeast(1))
        }
        return cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
    }

    fun formatClockTime(hour: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    /**
     * Formats remaining milliseconds as `HH:MM:SS` when >= 1 hour, or `MM:SS` when < 1 hour.
     */
    fun formatCountdownDigital(remainingMillis: Long): String {
        val totalSeconds = ((remainingMillis + 999L) / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    /**
     * Formats remaining milliseconds in concise Indonesian human-readable form
     * (e.g., "2 jam 10 menit", "35 menit", "< 1 menit").
     */
    fun formatDurationIndonesian(remainingMillis: Long): String {
        val totalMinutes = ((remainingMillis + 59_999L) / 60_000L).coerceAtLeast(0L)
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return when {
            hours > 0L && minutes > 0L -> "$hours jam $minutes menit"
            hours > 0L -> "$hours jam"
            minutes > 0L -> "$minutes menit"
            else -> "< 1 menit"
        }
    }

    /**
     * Returns progress in [0f, 1f] representing elapsed fraction of the scheduled countdown.
     */
    fun computeProgress(remainingMillis: Long, totalDurationMillis: Long): Float {
        if (totalDurationMillis <= 0L) return 1f
        val elapsed = (totalDurationMillis - remainingMillis).coerceIn(0L, totalDurationMillis)
        return (elapsed.toFloat() / totalDurationMillis.toFloat()).coerceIn(0f, 1f)
    }
}
