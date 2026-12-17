package com.ganz.launcher.feature.home.widgets.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.AppIconBox
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem

@Composable
fun FavoritesWidget(
    item: HomeWorkspaceItem,
    favoriteApps: List<AppInfo>,
    cellWidthDp: Dp,
    cellHeightDp: Dp,
    maxColumns: Int,
    isEditMode: Boolean,
    isSelectedForResize: Boolean,
    onLaunchApp: (String) -> Unit,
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

    val isSingleRow = item.rowSpan <= 1
    val gridCols = if (isSingleRow) {
        (item.colSpan * 2).coerceIn(2, 6)
    } else {
        if (item.colSpan >= 3) 4 else 2
    }
    val gridRows = if (isSingleRow) 1 else 2
    val maxIcons = gridCols * gridRows
    val maxIconDp = if (isSingleRow) 34.dp else 38.dp
    val displayApps = remember(favoriteApps, maxIcons) {
        favoriteApps.take(maxIcons)
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Frosted Glass Blur Container matching HomeFolderTile styling
        ModernBlurPanel(
            modifier = Modifier.fillMaxSize(),
            cornerRadius = 22.dp,
            tintAlpha = 0.50f,
            highlightBorder = isEditMode || isSelectedForResize,
            accentColor = if (isSelectedForResize) colors.accentCyan else colors.primaryViolet
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = colors.accentCyan,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Favorit",
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${displayApps.size}",
                        color = colors.accentCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (displayApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada favorit",
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
                    ) {
                        for (rowIdx in 0 until gridRows) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (colIdx in 0 until gridCols) {
                                    val idx = rowIdx * gridCols + colIdx
                                    val app = displayApps.getOrNull(idx)
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (app != null) {
                                            AppIconBox(
                                                iconBitmap = app.iconBitmap,
                                                label = app.label,
                                                modifier = Modifier
                                                    .sizeIn(maxWidth = maxIconDp, maxHeight = maxIconDp)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        if (isEditMode) onSelectResize()
                                                        else onLaunchApp(app.packageName)
                                                    },
                                                shape = RoundedCornerShape(10.dp),
                                                backgroundColor = colors.glassPanel.copy(alpha = 0.55f),
                                                contentPadding = 3.dp,
                                                fallbackFontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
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
                        contentDescription = "Atur ukuran favorit",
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
                        contentDescription = "Hapus widget favorit",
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
                                    val newRow = (item.rowSpan + stepY).coerceIn(1, 3)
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
