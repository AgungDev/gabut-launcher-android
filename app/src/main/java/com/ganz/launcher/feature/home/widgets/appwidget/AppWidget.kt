package com.ganz.launcher.feature.home.widgets.appwidget

import android.view.ViewGroup
import android.widget.FrameLayout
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
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.platform.AppWidgetHostManager
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import kotlin.math.roundToInt

@Composable
fun AppWidget(
    item: HomeWorkspaceItem,
    appWidgetHostManager: AppWidgetHostManager,
    widthDp: Dp,
    heightDp: Dp,
    cellWidthDp: Dp,
    cellHeightDp: Dp,
    maxColumns: Int,
    isEditMode: Boolean,
    isSelectedForResize: Boolean,
    onSelectResize: () -> Unit,
    onLongClickOnly: () -> Unit,
    onWidgetDragStart: () -> Unit,
    onWidgetDragDelta: (Float, Float) -> Unit,
    onWidgetDragEnd: (Boolean) -> Unit,
    onResizeBySpan: (Int, Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCustomColors.current
    val density = LocalDensity.current

    val providerInfo = remember(item.appWidgetId, item.widgetProviderComponent) {
        appWidgetHostManager.getProviderInfo(item.appWidgetId, item.widgetProviderComponent)
    }

    val latestDragStart by rememberUpdatedState(onWidgetDragStart)
    val latestDragDelta by rememberUpdatedState(onWidgetDragDelta)
    val latestDragEnd by rememberUpdatedState(onWidgetDragEnd)
    val latestLongClickOnly by rememberUpdatedState(onLongClickOnly)

    val cellWidthPx = with(density) { cellWidthDp.toPx().coerceAtLeast(48f) }
    val cellHeightPx = with(density) { cellHeightDp.toPx().coerceAtLeast(48f) }

    var dragAccumX by remember(item.id, item.colSpan) { mutableFloatStateOf(0f) }
    var dragAccumY by remember(item.id, item.rowSpan) { mutableFloatStateOf(0f) }

    val widgetCornerShape = RoundedCornerShape(18.dp)

    Box(modifier = modifier.fillMaxSize()) {
        // Borderless, clean Android App Widget directly on wallpaper (no blur/border wrapper)
        if (providerInfo != null && item.appWidgetId >= 0) {
            val targetWidthInt = widthDp.value.roundToInt().coerceAtLeast(48)
            val targetHeightInt = heightDp.value.roundToInt().coerceAtLeast(48)

            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(widgetCornerShape),
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        clipChildren = true
                        clipToPadding = true
                        val hostView = appWidgetHostManager.getOrCreateHostView(
                            context = ctx,
                            appWidgetId = item.appWidgetId,
                            providerInfo = providerInfo
                        )
                        hostView.interceptTouchesForEditMode = isEditMode || isSelectedForResize
                        hostView.onWidgetDragStart = { latestDragStart() }
                        hostView.onWidgetDragDelta = { dx, dy -> latestDragDelta(dx, dy) }
                        hostView.onWidgetDragEnd = { didMove ->
                            if (didMove) {
                                latestDragEnd(true)
                            } else {
                                latestDragEnd(false)
                                latestLongClickOnly()
                            }
                        }
                        (hostView.parent as? ViewGroup)?.removeView(hostView)
                        addView(
                            hostView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                        appWidgetHostManager.updateWidgetSize(hostView, targetWidthInt, targetHeightInt)
                    }
                },
                update = { container ->
                    val hostView = appWidgetHostManager.getOrCreateHostView(
                        context = container.context,
                        appWidgetId = item.appWidgetId,
                        providerInfo = providerInfo
                    )
                    hostView.interceptTouchesForEditMode = isEditMode || isSelectedForResize
                    hostView.onWidgetDragStart = { latestDragStart() }
                    hostView.onWidgetDragDelta = { dx, dy -> latestDragDelta(dx, dy) }
                    hostView.onWidgetDragEnd = { didMove ->
                        if (didMove) {
                            latestDragEnd(true)
                        } else {
                            latestDragEnd(false)
                            latestLongClickOnly()
                        }
                    }
                    if (hostView.parent != container) {
                        (hostView.parent as? ViewGroup)?.removeView(hostView)
                        container.removeAllViews()
                        container.addView(
                            hostView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                    appWidgetHostManager.updateWidgetSize(hostView, targetWidthInt, targetHeightInt)
                }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(widgetCornerShape)
                    .background(colors.secondaryBackground.copy(alpha = 0.5f))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Widgets,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.widgetLabel.ifBlank { "Widget tidak tersedia" },
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Only show selection outline & resize/delete controls during Edit Mode or Resize Mode
        if (isEditMode || isSelectedForResize) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(widgetCornerShape)
                    .background(
                        if (isSelectedForResize) colors.accentCyan.copy(alpha = 0.08f)
                        else Color.Transparent
                    )
                    .border(
                        width = if (isSelectedForResize) 2.dp else 1.2.dp,
                        color = if (isSelectedForResize) colors.accentCyan else colors.primaryViolet.copy(alpha = 0.7f),
                        shape = widgetCornerShape
                    )
                    .clickable(onClick = onSelectResize)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.secondaryBackground.copy(alpha = 0.85f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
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
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (isSelectedForResize) colors.accentCyan else colors.electricBlue)
                        .clickable(onClick = onSelectResize),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AspectRatio,
                        contentDescription = "Atur ukuran widget",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Hapus widget",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // Interactive bottom-right drag-to-resize handle
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(30.dp)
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
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
