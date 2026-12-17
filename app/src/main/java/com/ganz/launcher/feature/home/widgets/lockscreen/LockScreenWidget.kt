package com.ganz.launcher.feature.home.widgets.lockscreen

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.core.platform.LockScheduleState
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import kotlinx.coroutines.delay

@Composable
fun LockScreenWidget(
    item: HomeWorkspaceItem,
    scheduleState: LockScheduleState,
    isDeviceAdminActive: Boolean,
    cellWidthDp: Dp,
    cellHeightDp: Dp,
    maxColumns: Int,
    isEditMode: Boolean,
    isSelectedForResize: Boolean,
    onOpenScheduleDialog: () -> Unit,
    onQuickLockNow: () -> Unit,
    onCancelSchedule: () -> Unit,
    onCountdownExpired: () -> Unit,
    onSelectResize: () -> Unit,
    onResizeBySpan: (Int, Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCustomColors.current
    val density = LocalDensity.current

    val cellWidthPx = with(density) { cellWidthDp.toPx().coerceAtLeast(48f) }
    val cellHeightPx = with(density) { cellHeightDp.toPx().coerceAtLeast(48f) }

    var dragAccumX by remember(item.id, item.colSpan) { mutableFloatStateOf(0f) }
    var dragAccumY by remember(item.id, item.rowSpan) { mutableFloatStateOf(0f) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(scheduleState.isScheduled, scheduleState.targetEpochMillis) {
        if (!scheduleState.isScheduled) return@LaunchedEffect
        while (true) {
            val current = System.currentTimeMillis()
            nowMillis = current
            if (current >= scheduleState.targetEpochMillis) {
                onCountdownExpired()
                break
            }
            delay(1000L)
        }
    }

    val isActiveCountdown = scheduleState.isScheduled && scheduleState.targetEpochMillis > nowMillis
    val remainingMillis = if (isActiveCountdown) {
        (scheduleState.targetEpochMillis - nowMillis).coerceAtLeast(0L)
    } else {
        0L
    }
    val progress = if (isActiveCountdown) {
        LockScheduleCalculator.computeProgress(remainingMillis, scheduleState.totalDurationMillis)
    } else {
        0f
    }

    val isExpanded = item.rowSpan >= 2 || item.colSpan >= 3

    Box(modifier = modifier.fillMaxSize()) {
        ModernBlurPanel(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = !isEditMode) { onOpenScheduleDialog() },
            cornerRadius = 22.dp,
            tintAlpha = 0.50f,
            highlightBorder = isEditMode || isSelectedForResize || isActiveCountdown,
            accentColor = when {
                isSelectedForResize -> colors.accentCyan
                isActiveCountdown -> colors.accentCyan
                else -> colors.primaryViolet
            }
        ) {
            if (isActiveCountdown) {
                ActiveCountdownContent(
                    scheduleState = scheduleState,
                    remainingMillis = remainingMillis,
                    progress = progress,
                    isExpanded = isExpanded,
                    isEditMode = isEditMode,
                    onCancelSchedule = onCancelSchedule,
                    onQuickLockNow = onQuickLockNow
                )
            } else {
                IdleLockContent(
                    isDeviceAdminActive = isDeviceAdminActive,
                    isExpanded = isExpanded,
                    isEditMode = isEditMode,
                    onQuickLockNow = onQuickLockNow
                )
            }
        }

        if (isEditMode || isSelectedForResize) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (isSelectedForResize) colors.accentCyan else colors.electricBlue)
                        .clickable(onClick = onSelectResize),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AspectRatio,
                        contentDescription = "Atur ukuran widget kunci layar",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Hapus widget kunci layar",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.primaryViolet.copy(alpha = 0.92f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                    .pointerInput(item.id, item.colSpan, item.rowSpan, maxColumns, cellWidthPx, cellHeightPx) {
                        detectDragGestures(
                            onDragStart = {
                                dragAccumX = 0f
                                dragAccumY = 0f
                                onSelectResize()
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragAccumX += dragAmount.x
                                dragAccumY += dragAmount.y

                                val stepX = (dragAccumX / (cellWidthPx * 0.65f)).toInt()
                                val stepY = (dragAccumY / (cellHeightPx * 0.65f)).toInt()

                                if (stepX != 0 || stepY != 0) {
                                    val newCol = (item.colSpan + stepX).coerceIn(2, maxColumns)
                                    val newRow = (item.rowSpan + stepY).coerceIn(1, 2)
                                    if (newCol != item.colSpan || newRow != item.rowSpan) {
                                        dragAccumX = 0f
                                        dragAccumY = 0f
                                        onResizeBySpan(newCol, newRow)
                                    }
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.OpenInFull,
                    contentDescription = "Seret untuk atur ukuran",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun ActiveCountdownContent(
    scheduleState: LockScheduleState,
    remainingMillis: Long,
    progress: Float,
    isExpanded: Boolean,
    isEditMode: Boolean,
    onCancelSchedule: () -> Unit,
    onQuickLockNow: () -> Unit
) {
    val colors = LocalCustomColors.current
    val pulseTransition = rememberInfiniteTransition(label = "lock_pulse")
    val dotAlphaState = pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lock_dot_alpha"
    )

    val targetClockText = LockScheduleCalculator.formatClockTime(
        scheduleState.targetHour,
        scheduleState.targetMinute
    )
    val digitalCountdown = LockScheduleCalculator.formatCountdownDigital(remainingMillis)
    val parts = digitalCountdown.split(":")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Minimalist Header: Active dot + Target lock time + quick cancel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .graphicsLayer { alpha = dotAlphaState.value }
                        .clip(CircleShape)
                        .background(colors.accentCyan)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isExpanded && scheduleState.isTomorrow) {
                        "Kunci Besok $targetClockText"
                    } else {
                        "Kunci $targetClockText"
                    },
                    color = colors.accentCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!isEditMode) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(colors.glassPanel.copy(alpha = 0.65f))
                        .clickable(onClick = onCancelSchedule),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Batalkan jadwal kunci",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        // Main Countdown Display
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val countdownAnnotated = buildAnnotatedString {
                    if (parts.size == 3) {
                        withStyle(SpanStyle(color = colors.textPrimary, fontWeight = FontWeight.Bold)) {
                            append(parts[0])
                        }
                        withStyle(SpanStyle(color = colors.primaryViolet, fontWeight = FontWeight.SemiBold)) {
                            append(":${parts[1]}")
                        }
                        withStyle(SpanStyle(color = colors.accentCyan.copy(alpha = 0.9f), fontWeight = FontWeight.Medium)) {
                            append(":${parts[2]}")
                        }
                    } else {
                        withStyle(SpanStyle(color = colors.textPrimary, fontWeight = FontWeight.Bold)) {
                            append(parts.getOrElse(0) { "00" })
                        }
                        withStyle(SpanStyle(color = colors.accentCyan, fontWeight = FontWeight.SemiBold)) {
                            append(":${parts.getOrElse(1) { "00" }}")
                        }
                    }
                }
                Text(
                    text = countdownAnnotated,
                    fontSize = if (isExpanded) 28.sp else 21.sp,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip
                )
                if (isExpanded) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Sisa ${LockScheduleCalculator.formatDurationIndonesian(remainingMillis)}",
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isExpanded && !isEditMode) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    colors.primaryViolet.copy(alpha = 0.75f),
                                    colors.electricBlue.copy(alpha = 0.75f)
                                )
                            )
                        )
                        .clickable(onClick = onQuickLockNow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Kunci sekarang",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        // Sleek Thin Countdown Progress Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = (1f - progress).coerceIn(0.03f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(colors.primaryViolet, colors.accentCyan)
                        )
                    )
            )
        }
    }
}

@Composable
private fun IdleLockContent(
    isDeviceAdminActive: Boolean,
    isExpanded: Boolean,
    isEditMode: Boolean,
    onQuickLockNow: () -> Unit
) {
    val colors = LocalCustomColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LockClock,
                    contentDescription = null,
                    tint = colors.accentCyan,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Kunci Layar",
                    color = colors.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!isDeviceAdminActive) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFB74D))
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isDeviceAdminActive) "Atur Waktu" else "Aktifkan Izin",
                    color = colors.textPrimary,
                    fontSize = if (isExpanded) 15.sp else 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isDeviceAdminActive) "Auto mati layar" else "Ketuk untuk atur",
                    color = colors.textSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .size(if (isExpanded) 36.dp else 32.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                colors.primaryViolet.copy(alpha = 0.85f),
                                colors.electricBlue.copy(alpha = 0.85f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.25f),
                        shape = CircleShape
                    )
                    .clickable(enabled = !isEditMode, onClick = onQuickLockNow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Kunci layar sekarang",
                    tint = Color.White,
                    modifier = Modifier.size(if (isExpanded) 17.dp else 15.dp)
                )
            }
        }
    }
}
