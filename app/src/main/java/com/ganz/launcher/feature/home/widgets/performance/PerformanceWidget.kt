package com.ganz.launcher.feature.home.widgets.performance

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PerformanceWidget(
    item: HomeWorkspaceItem,
    cellWidthDp: Dp,
    cellHeightDp: Dp,
    maxColumns: Int,
    isEditMode: Boolean,
    isSelectedForResize: Boolean,
    onOpenDetail: () -> Unit,
    onSelectResize: () -> Unit,
    onResizeBySpan: (Int, Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalCustomColors.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val cellWidthPx = with(density) { cellWidthDp.toPx().coerceAtLeast(48f) }
    val cellHeightPx = with(density) { cellHeightDp.toPx().coerceAtLeast(48f) }

    var dragAccumX by remember(item.id, item.colSpan) { mutableFloatStateOf(0f) }
    var dragAccumY by remember(item.id, item.rowSpan) { mutableFloatStateOf(0f) }

    var snapshot by remember { mutableStateOf(PerformanceMonitor.readSnapshot(context)) }
    var isCleaning by remember { mutableStateOf(false) }
    var justCleanedText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            snapshot = withContext(Dispatchers.IO) { PerformanceMonitor.readSnapshot(context) }
            delay(4000L)
        }
    }

    fun triggerClean() {
        if (isCleaning) return
        scope.launch {
            isCleaning = true
            val result = PerformanceMonitor.cleanMemory(context)
            snapshot = result.updatedSnapshot
            isCleaning = false
            justCleanedText = if (result.totalFreedBytes >= 1024L * 1024L) {
                "-${PerformanceMonitor.formatBytesCompact(result.totalFreedBytes)}"
            } else {
                "Optimal"
            }
            delay(2200L)
            justCleanedText = null
        }
    }

    val isWide = item.colSpan >= 3

    Box(modifier = modifier.fillMaxSize()) {
        ModernBlurPanel(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = !isEditMode) { onOpenDetail() },
            cornerRadius = 22.dp,
            tintAlpha = 0.50f,
            highlightBorder = isEditMode || isSelectedForResize || isCleaning,
            accentColor = if (isSelectedForResize || isCleaning) colors.accentCyan else colors.primaryViolet
        ) {
            if (isWide) {
                WidePerformanceContent(
                    snapshot = snapshot,
                    isCleaning = isCleaning,
                    justCleanedText = justCleanedText,
                    isEditMode = isEditMode,
                    onCleanClick = { triggerClean() }
                )
            } else {
                CompactPerformanceContent(
                    snapshot = snapshot,
                    isCleaning = isCleaning,
                    justCleanedText = justCleanedText,
                    isEditMode = isEditMode,
                    onCleanClick = { triggerClean() }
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
                        contentDescription = "Atur ukuran widget performa",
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
                        contentDescription = "Hapus widget performa",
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
private fun WidePerformanceContent(
    snapshot: DevicePerformanceSnapshot,
    isCleaning: Boolean,
    justCleanedText: String?,
    isEditMode: Boolean,
    onCleanClick: () -> Unit
) {
    val colors = LocalCustomColors.current

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // RAM Metric Column
        MetricProgressBlock(
            icon = Icons.Default.Memory,
            label = "RAM",
            percent = snapshot.ramUsagePercent,
            detail = "${PerformanceMonitor.formatBytesCompact(snapshot.ramUsedBytes)} / ${PerformanceMonitor.formatBytesCompact(snapshot.ramTotalBytes)}",
            accentStart = colors.primaryViolet,
            accentEnd = colors.accentCyan,
            modifier = Modifier.weight(1f)
        )

        // Subtle Vertical Divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight(0.62f)
                .background(Color.White.copy(alpha = 0.12f))
        )

        // Disk Metric Column
        MetricProgressBlock(
            icon = Icons.Default.Storage,
            label = "Disk",
            percent = snapshot.diskUsagePercent,
            detail = "${PerformanceMonitor.formatBytesCompact(snapshot.diskUsedBytes)} / ${PerformanceMonitor.formatBytesCompact(snapshot.diskTotalBytes)}",
            accentStart = colors.electricBlue,
            accentEnd = colors.accentCyan,
            modifier = Modifier.weight(1f)
        )

        // Minimalist Clean Action Pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = if (justCleanedText != null) {
                            listOf(Color(0xFF00C853).copy(alpha = 0.85f), colors.accentCyan.copy(alpha = 0.85f))
                        } else {
                            listOf(colors.primaryViolet.copy(alpha = 0.88f), colors.electricBlue.copy(alpha = 0.88f))
                        }
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable(enabled = !isEditMode && !isCleaning, onClick = onCleanClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                when {
                    isCleaning -> {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    justCleanedText != null -> {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selesai",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = "Bersihkan memori",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = when {
                        isCleaning -> "Clean..."
                        justCleanedText != null -> justCleanedText
                        else -> "Clean"
                    },
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CompactPerformanceContent(
    snapshot: DevicePerformanceSnapshot,
    isCleaning: Boolean,
    justCleanedText: String?,
    isEditMode: Boolean,
    onCleanClick: () -> Unit
) {
    val colors = LocalCustomColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = justCleanedText ?: "Performa",
                color = if (justCleanedText != null) colors.accentCyan else colors.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(colors.primaryViolet.copy(alpha = 0.85f), colors.electricBlue.copy(alpha = 0.85f))
                        )
                    )
                    .clickable(enabled = !isEditMode && !isCleaning, onClick = onCleanClick),
                contentAlignment = Alignment.Center
            ) {
                if (isCleaning) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 1.8.dp,
                        modifier = Modifier.size(12.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (justCleanedText != null) Icons.Default.Check else Icons.Default.CleaningServices,
                        contentDescription = "Bersihkan memori",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        CompactMetricBar(
            label = "RAM",
            percent = snapshot.ramUsagePercent,
            accentStart = colors.primaryViolet,
            accentEnd = colors.accentCyan
        )

        CompactMetricBar(
            label = "Disk",
            percent = snapshot.diskUsagePercent,
            accentStart = colors.electricBlue,
            accentEnd = colors.accentCyan
        )
    }
}

@Composable
private fun MetricProgressBlock(
    icon: ImageVector,
    label: String,
    percent: Int,
    detail: String,
    accentStart: Color,
    accentEnd: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalCustomColors.current
    val animatedFraction by animateFloatAsState(
        targetValue = (percent / 100f).coerceIn(0.03f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "metric_bar_$label"
    )
    val barBrush = if (percent >= 85) {
        Brush.horizontalGradient(listOf(Color(0xFFFF7043), Color(0xFFFF5252)))
    } else {
        Brush.horizontalGradient(listOf(accentStart, accentEnd))
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.accentCyan,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    color = colors.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "$percent%",
                color = if (percent >= 85) Color(0xFFFF8A80) else colors.accentCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(barBrush)
            )
        }

        Text(
            text = detail,
            color = colors.textSecondary,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CompactMetricBar(
    label: String,
    percent: Int,
    accentStart: Color,
    accentEnd: Color
) {
    val colors = LocalCustomColors.current
    val animatedFraction by animateFloatAsState(
        targetValue = (percent / 100f).coerceIn(0.04f, 1f),
        animationSpec = tween(durationMillis = 400),
        label = "compact_metric_$label"
    )

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = colors.textSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$percent%",
                color = if (percent >= 85) Color(0xFFFF8A80) else colors.textPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (percent >= 85) Brush.horizontalGradient(listOf(Color(0xFFFF7043), Color(0xFFFF5252)))
                        else Brush.horizontalGradient(listOf(accentStart, accentEnd))
                    )
            )
        }
    }
}
