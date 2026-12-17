package com.ganz.launcher.feature.home.widgets.clock

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.ganz.launcher.core.design.theme.rememberClockState
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem

@Composable
fun ClockWidget(
    item: HomeWorkspaceItem,
    widthDp: Dp,
    heightDp: Dp,
    cellWidthDp: Dp,
    cellHeightDp: Dp,
    maxColumns: Int,
    isEditMode: Boolean,
    isSelectedForResize: Boolean,
    onSelectResize: () -> Unit,
    onResizeBySpan: (Int, Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCustomColors.current
    val density = LocalDensity.current
    val clockState = rememberClockState()

    val cellWidthPx = with(density) { cellWidthDp.toPx().coerceAtLeast(48f) }
    val cellHeightPx = with(density) { cellHeightDp.toPx().coerceAtLeast(48f) }

    var dragAccumX by remember(item.id, item.colSpan) { mutableFloatStateOf(0f) }
    var dragAccumY by remember(item.id, item.rowSpan) { mutableFloatStateOf(0f) }

    val timeFontSize = remember(widthDp, heightDp, item.colSpan, item.rowSpan) {
        when {
            item.colSpan <= 1 -> 26.sp
            item.rowSpan >= 2 && item.colSpan >= 3 -> 64.sp
            item.colSpan >= 3 -> 54.sp
            widthDp < 150.dp -> 42.sp
            else -> 48.sp
        }
    }
    val dateFontSize = remember(item.colSpan, item.rowSpan) {
        when {
            item.colSpan <= 1 -> 10.sp
            item.rowSpan >= 2 && item.colSpan >= 3 -> 16.sp
            else -> 14.sp
        }
    }

    val widgetShape = RoundedCornerShape(18.dp)

    Box(modifier = modifier.fillMaxSize()) {
        // Clean, borderless clock matching the GABUT design directly on the wallpaper
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            val clockAnnotated = buildAnnotatedString {
                withStyle(style = SpanStyle(color = colors.textPrimary)) {
                    append(clockState.hourString)
                }
                withStyle(style = SpanStyle(color = colors.primaryViolet)) {
                    append(":${clockState.minuteString}")
                }
            }
            Text(
                text = clockAnnotated,
                fontSize = timeFontSize,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-1).sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = clockState.dateString,
                color = colors.textPrimary.copy(alpha = 0.9f),
                fontSize = dateFontSize,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isEditMode || isSelectedForResize) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(widgetShape)
                    .background(
                        if (isSelectedForResize) colors.accentCyan.copy(alpha = 0.08f)
                        else Color.Transparent
                    )
                    .border(
                        width = if (isSelectedForResize) 2.dp else 1.2.dp,
                        color = if (isSelectedForResize) colors.accentCyan else colors.primaryViolet.copy(alpha = 0.7f),
                        shape = widgetShape
                    )
                    .clickable(onClick = onSelectResize)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.secondaryBackground.copy(alpha = 0.85f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${item.colSpan}×${item.rowSpan}",
                    color = colors.accentCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp),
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
                        contentDescription = "Atur ukuran widget waktu",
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
                        contentDescription = "Hapus widget waktu",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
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
                                    val newCol = (item.colSpan + stepX).coerceIn(1, maxColumns)
                                    val newRow = (item.rowSpan + stepY).coerceIn(1, 4)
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
