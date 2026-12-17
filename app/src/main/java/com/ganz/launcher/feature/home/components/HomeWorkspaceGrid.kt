package com.ganz.launcher.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.ganz.launcher.core.design.theme.GlassActionPill
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.AppWidgetHostManager
import com.ganz.launcher.core.platform.LockScheduleState
import com.ganz.launcher.feature.home.model.GridPlacement
import com.ganz.launcher.feature.home.model.HomeGridSpec
import com.ganz.launcher.feature.home.model.HomeItemType
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import com.ganz.launcher.feature.home.model.packGridItems
import com.ganz.launcher.feature.home.widgets.appwidget.AppWidget
import com.ganz.launcher.feature.home.widgets.clock.ClockWidget
import com.ganz.launcher.feature.home.widgets.favorites.FavoritesWidget
import com.ganz.launcher.feature.home.widgets.lockscreen.LockScreenWidget
import com.ganz.launcher.feature.home.widgets.performance.PerformanceWidget
import com.ganz.launcher.feature.home.widgets.recents.RecentsWidget
import kotlin.math.hypot
import kotlin.math.roundToInt

private data class ActiveDragState(
    val placement: GridPlacement,
    val translation: Offset = Offset.Zero,
    val hasMovedEnough: Boolean = false
)

@Composable
fun HomeWorkspaceGrid(
    items: List<HomeWorkspaceItem>,
    gridSpec: HomeGridSpec,
    appsByPackage: Map<String, AppInfo>,
    favoriteApps: List<AppInfo>,
    recentApps: List<AppInfo>,
    lockScheduleState: LockScheduleState,
    isDeviceAdminActive: Boolean,
    appWidgetHostManager: AppWidgetHostManager,
    isEditMode: Boolean,
    isFirstAndOnlyEmptyPage: Boolean,
    selectedResizeItemId: String?,
    onActivateEditMode: () -> Unit,
    onDraggingStateChanged: (Boolean) -> Unit,
    onMoveItemToCell: (HomeWorkspaceItem, Int, Int) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenFolder: (HomeWorkspaceItem) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenPerformanceDetail: () -> Unit,
    onOpenLockScheduleDialog: () -> Unit,
    onQuickLockNow: () -> Unit,
    onCancelLockSchedule: () -> Unit,
    onLockCountdownExpired: () -> Unit,
    onLongClickItem: (HomeWorkspaceItem) -> Unit,
    onSelectResizeItem: (HomeWorkspaceItem) -> Unit,
    onResizeItem: (HomeWorkspaceItem, Int, Int) -> Unit,
    onToggleFolderSize: (HomeWorkspaceItem) -> Unit,
    onRemoveItem: (HomeWorkspaceItem) -> Unit,
    onQuickAddApp: () -> Unit,
    onQuickAddFolder: () -> Unit,
    onQuickAddWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCustomColors.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    if (items.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isEditMode || isFirstAndOnlyEmptyPage) {
                ModernBlurPanel(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    tintAlpha = 0.44f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isEditMode) "Halaman Kosong" else "Home Siap Dikustomisasi",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tambahkan aplikasi, buat folder, atau pasang widget aplikasi. Tekan lama & geser item untuk mengatur posisinya.",
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassActionPill(
                                onClick = onQuickAddApp,
                                cornerRadius = 16.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Apps,
                                        contentDescription = null,
                                        tint = colors.accentCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Aplikasi",
                                        color = colors.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            GlassActionPill(
                                onClick = onQuickAddFolder,
                                cornerRadius = 16.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CreateNewFolder,
                                        contentDescription = null,
                                        tint = colors.electricBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Folder",
                                        color = colors.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            GlassActionPill(
                                onClick = onQuickAddWidget,
                                cornerRadius = 16.dp,
                                accentColor = colors.primaryViolet
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Widgets,
                                        contentDescription = null,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Widget",
                                        color = colors.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                GlassActionPill(
                    onClick = onQuickAddApp,
                    cornerRadius = 20.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = colors.accentCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tambah ke halaman ini",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        return
    }

    val (placements, occupiedRows) = remember(items, gridSpec.columns) {
        packGridItems(items, gridSpec.columns)
    }

    var activeDrag by remember { mutableStateOf<ActiveDragState?>(null) }
    var measuredCellWidthPx by remember { mutableFloatStateOf(with(density) { gridSpec.cellWidth.toPx() }) }

    val hSpacePx = with(density) { gridSpec.horizontalSpacing.toPx() }
    val vSpacePx = with(density) { gridSpec.verticalSpacing.toPx() }
    val cellHeightPx = with(density) { gridSpec.cellHeight.toPx().coerceAtLeast(1f) }
    val moveThresholdPx = with(density) { 10.dp.toPx() }

    val latestMoveItemToCell by rememberUpdatedState(onMoveItemToCell)
    val latestLongClickItem by rememberUpdatedState(onLongClickItem)
    val latestDraggingChanged by rememberUpdatedState(onDraggingStateChanged)
    val latestActivateEditMode by rememberUpdatedState(onActivateEditMode)

    DisposableEffect(Unit) {
        onDispose { latestDraggingChanged(false) }
    }

    val totalDisplayRows = maxOf(
        gridSpec.visibleRows,
        occupiedRows + if (activeDrag != null) 1 else 0
    )

    fun computeTargetCell(drag: ActiveDragState): Pair<Int, Int> {
        val stepX = (measuredCellWidthPx + hSpacePx).coerceAtLeast(1f)
        val stepY = (cellHeightPx + vSpacePx).coerceAtLeast(1f)
        val originX = drag.placement.col * stepX
        val originY = drag.placement.row * stepY
        val maxCol = (gridSpec.columns - drag.placement.colSpan).coerceAtLeast(0)
        val maxRow = (totalDisplayRows - drag.placement.rowSpan).coerceAtLeast(0)
        val targetCol = ((originX + drag.translation.x) / stepX).roundToInt().coerceIn(0, maxCol)
        val targetRow = ((originY + drag.translation.y) / stepY).roundToInt().coerceIn(0, maxRow)
        return targetCol to targetRow
    }

    fun startDrag(placement: GridPlacement) {
        activeDrag = ActiveDragState(placement = placement, translation = Offset.Zero, hasMovedEnough = false)
        latestActivateEditMode()
        latestDraggingChanged(true)
    }

    fun updateDrag(dx: Float, dy: Float) {
        val current = activeDrag ?: return
        val newTranslation = Offset(current.translation.x + dx, current.translation.y + dy)
        val moved = current.hasMovedEnough || hypot(newTranslation.x, newTranslation.y) > moveThresholdPx
        activeDrag = current.copy(translation = newTranslation, hasMovedEnough = moved)
    }

    fun finishDrag(commitMove: Boolean, openActionMenuIfNotMoved: Boolean) {
        val current = activeDrag
        activeDrag = null
        latestDraggingChanged(false)
        if (current == null) return

        if (commitMove && current.hasMovedEnough) {
            val (targetCol, targetRow) = computeTargetCell(current)
            latestMoveItemToCell(current.placement.item, targetCol, targetRow)
        } else if (openActionMenuIfNotMoved && !current.hasMovedEnough) {
            latestLongClickItem(current.placement.item)
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(state = scrollState, enabled = activeDrag == null)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle drop target grid slot preview while dragging an item
            activeDrag?.let { drag ->
                val (previewCol, previewRow) = computeTargetCell(drag)
                val stepX = measuredCellWidthPx + hSpacePx
                val stepY = cellHeightPx + vSpacePx
                val previewX = (previewCol * stepX).roundToInt()
                val previewY = (previewRow * stepY).roundToInt()
                val previewW = with(density) {
                    (measuredCellWidthPx * drag.placement.colSpan + hSpacePx * (drag.placement.colSpan - 1))
                        .coerceAtLeast(1f).toDp()
                }
                val previewH = with(density) {
                    (cellHeightPx * drag.placement.rowSpan + vSpacePx * (drag.placement.rowSpan - 1))
                        .coerceAtLeast(1f).toDp()
                }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(previewX, previewY) }
                        .size(width = previewW, height = previewH)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.accentCyan.copy(alpha = 0.16f))
                        .border(
                            width = 1.6.dp,
                            color = colors.accentCyan.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(20.dp)
                        )
                )
            }

            Layout(
                modifier = Modifier.fillMaxWidth(),
                content = {
                    placements.forEach { placement ->
                        val item = placement.item
                        val isDraggingThis = activeDrag?.placement?.item?.id == item.id
                        val currentTranslation = if (isDraggingThis) activeDrag?.translation ?: Offset.Zero else Offset.Zero

                        val itemWidthDp = gridSpec.cellWidth * placement.colSpan +
                            gridSpec.horizontalSpacing * (placement.colSpan - 1)
                        val itemHeightDp = gridSpec.cellHeight * placement.rowSpan +
                            gridSpec.verticalSpacing * (placement.rowSpan - 1)

                        key(item.id) {
                            val dragModifier = when {
                                item.type == HomeItemType.APP_WIDGET && !isEditMode -> {
                                    // Normal-mode widget drag is driven natively by LauncherAppWidgetHostView
                                    Modifier
                                }

                                isEditMode -> {
                                    Modifier.pointerInput(item.id, placement.col, placement.row, isEditMode) {
                                        detectDragGestures(
                                            onDragStart = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                startDrag(placement)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                updateDrag(dragAmount.x, dragAmount.y)
                                            },
                                            onDragEnd = {
                                                finishDrag(commitMove = true, openActionMenuIfNotMoved = false)
                                            },
                                            onDragCancel = {
                                                finishDrag(commitMove = false, openActionMenuIfNotMoved = false)
                                            }
                                        )
                                    }
                                }

                                else -> {
                                    // Normal mode for Apps & Folders: long-press + drag moves; long-press without drag opens menu
                                    Modifier.pointerInput(item.id, placement.col, placement.row, isEditMode) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                startDrag(placement)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                updateDrag(dragAmount.x, dragAmount.y)
                                            },
                                            onDragEnd = {
                                                finishDrag(commitMove = true, openActionMenuIfNotMoved = true)
                                            },
                                            onDragCancel = {
                                                finishDrag(commitMove = false, openActionMenuIfNotMoved = false)
                                            }
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .zIndex(if (isDraggingThis) 100f else 0f)
                                    .graphicsLayer {
                                        translationX = currentTranslation.x
                                        translationY = currentTranslation.y
                                        scaleX = if (isDraggingThis) 1.06f else 1f
                                        scaleY = if (isDraggingThis) 1.06f else 1f
                                        alpha = if (isDraggingThis) 0.94f else 1f
                                    }
                                    .then(dragModifier)
                            ) {
                                when (item.type) {
                                    HomeItemType.APP -> {
                                        HomeAppIconTile(
                                            appInfo = appsByPackage[item.packageName],
                                            fallbackPackageName = item.packageName,
                                            iconSize = gridSpec.iconSize,
                                            isEditMode = isEditMode,
                                            onClick = {
                                                if (isEditMode) onLongClickItem(item)
                                                else onLaunchApp(item.packageName)
                                            },
                                            onRemove = { onRemoveItem(item) }
                                        )
                                    }

                                    HomeItemType.FOLDER -> {
                                        HomeFolderTile(
                                            folderItem = item,
                                            appsByPackage = appsByPackage,
                                            iconSize = gridSpec.iconSize,
                                            isEditMode = isEditMode,
                                            onOpenFolder = { onOpenFolder(item) },
                                            onLaunchDirectApp = onLaunchApp,
                                            onToggleFolderSize = { onToggleFolderSize(item) },
                                            onRemove = { onRemoveItem(item) }
                                        )
                                    }

                                    HomeItemType.APP_WIDGET -> {
                                        AppWidget(
                                            item = item,
                                            appWidgetHostManager = appWidgetHostManager,
                                            widthDp = itemWidthDp,
                                            heightDp = itemHeightDp,
                                            cellWidthDp = gridSpec.cellWidth,
                                            cellHeightDp = gridSpec.cellHeight,
                                            maxColumns = gridSpec.columns,
                                            isEditMode = isEditMode,
                                            isSelectedForResize = selectedResizeItemId == item.id,
                                            onSelectResize = { onSelectResizeItem(item) },
                                            onLongClickOnly = {
                                                latestActivateEditMode()
                                                onLongClickItem(item)
                                            },
                                            onWidgetDragStart = { startDrag(placement) },
                                            onWidgetDragDelta = { dx, dy -> updateDrag(dx, dy) },
                                            onWidgetDragEnd = { didMove ->
                                                finishDrag(commitMove = didMove, openActionMenuIfNotMoved = false)
                                            },
                                            onResizeBySpan = { newCol, newRow ->
                                                onResizeItem(item, newCol, newRow)
                                            },
                                            onDelete = { onRemoveItem(item) }
                                        )
                                    }

                                    HomeItemType.CLOCK_WIDGET -> {
                                        ClockWidget(
                                            item = item,
                                            widthDp = itemWidthDp,
                                            heightDp = itemHeightDp,
                                            cellWidthDp = gridSpec.cellWidth,
                                            cellHeightDp = gridSpec.cellHeight,
                                            maxColumns = gridSpec.columns,
                                            isEditMode = isEditMode,
                                            isSelectedForResize = selectedResizeItemId == item.id,
                                            onSelectResize = { onSelectResizeItem(item) },
                                            onResizeBySpan = { newCol, newRow ->
                                                onResizeItem(item, newCol, newRow)
                                            },
                                            onDelete = { onRemoveItem(item) }
                                        )
                                    }

                                    HomeItemType.FAVORITES_WIDGET -> {
                                        FavoritesWidget(
                                            item = item,
                                            favoriteApps = favoriteApps,
                                            cellWidthDp = gridSpec.cellWidth,
                                            cellHeightDp = gridSpec.cellHeight,
                                            maxColumns = gridSpec.columns,
                                            isEditMode = isEditMode,
                                            isSelectedForResize = selectedResizeItemId == item.id,
                                            onOpenFavorites = onOpenFavorites,
                                            onSelectResize = { onSelectResizeItem(item) },
                                            onResizeBySpan = { newCol, newRow ->
                                                onResizeItem(item, newCol, newRow)
                                            },
                                            onDelete = { onRemoveItem(item) }
                                        )
                                    }

                                    HomeItemType.RECENTS_WIDGET -> {
                                        RecentsWidget(
                                            recentApps = recentApps,
                                            isEditMode = isEditMode,
                                            onLaunchApp = onLaunchApp,
                                            onDelete = { onRemoveItem(item) }
                                        )
                                    }

                                    HomeItemType.LOCK_SCREEN_WIDGET -> {
                                        LockScreenWidget(
                                            item = item,
                                            scheduleState = lockScheduleState,
                                            isDeviceAdminActive = isDeviceAdminActive,
                                            cellWidthDp = gridSpec.cellWidth,
                                            cellHeightDp = gridSpec.cellHeight,
                                            maxColumns = gridSpec.columns,
                                            isEditMode = isEditMode,
                                            isSelectedForResize = selectedResizeItemId == item.id,
                                            onOpenScheduleDialog = onOpenLockScheduleDialog,
                                            onQuickLockNow = onQuickLockNow,
                                            onCancelSchedule = onCancelLockSchedule,
                                            onCountdownExpired = onLockCountdownExpired,
                                            onSelectResize = { onSelectResizeItem(item) },
                                            onResizeBySpan = { newCol, newRow ->
                                                onResizeItem(item, newCol, newRow)
                                            },
                                            onDelete = { onRemoveItem(item) }
                                        )
                                    }

                                    HomeItemType.PERFORMANCE_WIDGET -> {
                                        PerformanceWidget(
                                            item = item,
                                            cellWidthDp = gridSpec.cellWidth,
                                            cellHeightDp = gridSpec.cellHeight,
                                            maxColumns = gridSpec.columns,
                                            isEditMode = isEditMode,
                                            isSelectedForResize = selectedResizeItemId == item.id,
                                            onOpenDetail = onOpenPerformanceDetail,
                                            onSelectResize = { onSelectResizeItem(item) },
                                            onResizeBySpan = { newCol, newRow ->
                                                onResizeItem(item, newCol, newRow)
                                            },
                                            onDelete = { onRemoveItem(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            ) { measurables, constraints ->
                val totalWidth = constraints.maxWidth
                val actualCellWidthPx = ((totalWidth - hSpacePx * (gridSpec.columns - 1)) / gridSpec.columns)
                    .coerceAtLeast(1f)
                measuredCellWidthPx = actualCellWidthPx

                val placeables = measurables.mapIndexed { index, measurable ->
                    val p = placements[index]
                    val w = (actualCellWidthPx * p.colSpan + hSpacePx * (p.colSpan - 1)).roundToInt().coerceAtLeast(1)
                    val h = (cellHeightPx * p.rowSpan + vSpacePx * (p.rowSpan - 1)).roundToInt().coerceAtLeast(1)
                    measurable.measure(Constraints.fixed(w, h))
                }

                val totalHeight = (cellHeightPx * totalDisplayRows + vSpacePx * (totalDisplayRows - 1))
                    .roundToInt()
                    .coerceAtLeast(0)

                layout(totalWidth, totalHeight) {
                    placeables.forEachIndexed { index, placeable ->
                        val p = placements[index]
                        val x = (p.col * (actualCellWidthPx + hSpacePx)).roundToInt()
                        val y = (p.row * (cellHeightPx + vSpacePx)).roundToInt()
                        placeable.placeRelative(x, y)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
