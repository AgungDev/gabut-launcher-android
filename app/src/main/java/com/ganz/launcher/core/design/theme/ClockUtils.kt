package com.ganz.launcher.core.design.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ClockState(
    val hourString: String,
    val minuteString: String,
    val dateString: String
)

@Composable
fun rememberClockState(): ClockState {
    val hourFormat = remember { SimpleDateFormat("HH", Locale.ROOT) }
    val minuteFormat = remember { SimpleDateFormat("mm", Locale.ROOT) }
    val dateFormat = remember { SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()) }

    fun readClock(nowMillis: Long): ClockState {
        val date = Date(nowMillis)
        return ClockState(
            hourString = hourFormat.format(date),
            minuteString = minuteFormat.format(date),
            dateString = dateFormat.format(date)
        )
    }

    var clockState by remember { mutableStateOf(readClock(System.currentTimeMillis())) }

    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            val next = readClock(now)
            if (next != clockState) {
                clockState = next
            }
            // Sleep precisely until the start of the next minute instead of waking every second
            val millisIntoMinute = now % 60_000L
            val delayMs = (60_000L - millisIntoMinute + 50L).coerceIn(250L, 60_050L)
            delay(delayMs)
        }
    }

    return clockState
}
