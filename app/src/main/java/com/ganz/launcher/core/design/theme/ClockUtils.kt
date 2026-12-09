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
    var currentTime by remember { mutableStateOf(Date()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Date()
            delay(1000L)
        }
    }

    val hourFormat = remember { SimpleDateFormat("HH", Locale.ROOT) }
    val minuteFormat = remember { SimpleDateFormat("mm", Locale.ROOT) }
    val dateFormat = remember { SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()) }

    return remember(currentTime) {
        ClockState(
            hourString = hourFormat.format(currentTime),
            minuteString = minuteFormat.format(currentTime),
            dateString = dateFormat.format(currentTime)
        )
    }
}
