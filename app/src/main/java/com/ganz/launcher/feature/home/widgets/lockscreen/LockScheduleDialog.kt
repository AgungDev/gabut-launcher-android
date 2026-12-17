package com.ganz.launcher.feature.home.widgets.lockscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.core.platform.LockScheduleState
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun LockScheduleDialog(
    scheduleState: LockScheduleState,
    isDeviceAdminActive: Boolean,
    onDismiss: () -> Unit,
    onRequestDeviceAdmin: () -> Unit,
    onScheduleLock: (hour: Int, minute: Int) -> Unit,
    onCancelSchedule: () -> Unit,
    onLockNow: () -> Unit
) {
    val colors = LocalCustomColors.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val initialTarget = remember(scheduleState) {
        if (scheduleState.isScheduled) {
            scheduleState.targetHour to scheduleState.targetMinute
        } else {
            LockScheduleCalculator.addMinutesToClock(System.currentTimeMillis(), 30)
        }
    }

    var selectedHour by remember(initialTarget) { mutableIntStateOf(initialTarget.first) }
    var selectedMinute by remember(initialTarget) { mutableIntStateOf(initialTarget.second) }

    val previewTarget = remember(selectedHour, selectedMinute, nowMillis) {
        LockScheduleCalculator.computeNextTarget(selectedHour, selectedMinute, nowMillis)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ModernBlurPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            cornerRadius = 28.dp,
            tintAlpha = 0.84f,
            highlightBorder = true,
            accentColor = colors.accentCyan
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.primaryViolet.copy(alpha = 0.28f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LockClock,
                                contentDescription = null,
                                tint = colors.accentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Jadwal Kunci Layar",
                                color = colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Layar mati otomatis pada jam pilihan",
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(colors.glassPanel.copy(alpha = 0.65f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Device Admin Permission Banner (if not yet enabled)
                if (!isDeviceAdminActive) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFFFB74D).copy(alpha = 0.14f))
                            .border(
                                width = 1.dp,
                                color = Color(0xFFFFB74D).copy(alpha = 0.45f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(onClick = onRequestDeviceAdmin)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = Color(0xFFFFB74D),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Aktifkan Layanan Aksesibilitas",
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Pilih 'GABUT Auto Kunci Layar' agar sidik jari tetap aktif tanpa minta sandi ulang",
                                color = colors.textSecondary,
                                fontSize = 10.sp
                            )
                        }
                        Text(
                            text = "Aktifkan",
                            color = Color(0xFFFFB74D),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Modern 24-Hour Time Stepper (HH : MM)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.secondaryBackground.copy(alpha = 0.65f))
                        .padding(vertical = 14.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimeWheelColumn(
                        label = "Jam",
                        value = selectedHour,
                        onIncrement = { selectedHour = (selectedHour + 1) % 24 },
                        onDecrement = { selectedHour = (selectedHour + 23) % 24 }
                    )

                    Text(
                        text = ":",
                        color = colors.primaryViolet,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )

                    TimeWheelColumn(
                        label = "Menit",
                        value = selectedMinute,
                        onIncrement = { selectedMinute = (selectedMinute + 1) % 60 },
                        onDecrement = { selectedMinute = (selectedMinute + 59) % 60 }
                    )
                }

                // Quick Offset Presets (+15m, +30m, +1j, +2j)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(
                        "+15m" to 15,
                        "+30m" to 30,
                        "+1 Jam" to 60,
                        "+2 Jam" to 120
                    )
                    presets.forEach { (label, offsetMin) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.glassPanel.copy(alpha = 0.6f))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    val (h, m) = LockScheduleCalculator.addMinutesToClock(
                                        nowMillis = System.currentTimeMillis(),
                                        minutesFromNow = offsetMin
                                    )
                                    selectedHour = h
                                    selectedMinute = m
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = colors.accentCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Informative Live Countdown Summary
                val dayLabel = if (previewTarget.isTomorrow) "Besok" else "Hari ini"
                val clockLabel = LockScheduleCalculator.formatClockTime(selectedHour, selectedMinute)
                val durationLabel = LockScheduleCalculator.formatDurationIndonesian(previewTarget.remainingMillis)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.primaryViolet.copy(alpha = 0.16f))
                        .border(
                            width = 1.dp,
                            color = colors.accentCyan.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Terkunci $dayLabel pukul $clockLabel  •  Dalam $durationLabel",
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }

                // Primary Confirm Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(colors.primaryViolet, colors.electricBlue)
                            )
                        )
                        .clickable {
                            onScheduleLock(selectedHour, selectedMinute)
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (scheduleState.isScheduled) "Perbarui Countdown" else "Mulai Countdown",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Secondary Actions: Lock Now & Cancel Schedule
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.glassPanel.copy(alpha = 0.6f))
                            .clickable(onClick = onLockNow)
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = colors.accentCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Kunci Sekarang",
                            color = colors.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (scheduleState.isScheduled) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFF5252).copy(alpha = 0.18f))
                                .clickable {
                                    onCancelSchedule()
                                    onDismiss()
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TimerOff,
                                contentDescription = null,
                                tint = Color(0xFFFF6B6B),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Matikan Jadwal",
                                color = Color(0xFFFF6B6B),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeWheelColumn(
    label: String,
    value: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val colors = LocalCustomColors.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )

        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.glassPanel.copy(alpha = 0.65f))
                .clickable(onClick = onIncrement),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = "Tambah $label",
                tint = colors.accentCyan,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = String.format(Locale.US, "%02d", value),
            color = colors.textPrimary,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )

        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.glassPanel.copy(alpha = 0.65f))
                .clickable(onClick = onDecrement),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Kurangi $label",
                tint = colors.accentCyan,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
