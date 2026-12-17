package com.ganz.launcher.feature.home.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class HomeItemType {
    APP,
    FOLDER,
    APP_WIDGET,
    CLOCK_WIDGET,
    FAVORITES_WIDGET,
    RECENTS_WIDGET,
    LOCK_SCREEN_WIDGET,
    PERFORMANCE_WIDGET
}

@Immutable
data class HomeWorkspaceItem(
    val id: String,
    val type: HomeItemType,
    val pageIndex: Int = 0,
    val colSpan: Int = 1,
    val rowSpan: Int = 1,
    val orderIndex: Int = 0,
    val gridCol: Int = -1,
    val gridRow: Int = -1,
    val packageName: String = "",
    val folderTitle: String = "",
    val folderPackages: List<String> = emptyList(),
    val appWidgetId: Int = -1,
    val widgetProviderComponent: String = "",
    val widgetLabel: String = ""
)

@Immutable
data class HomeGridSpec(
    val columns: Int,
    val visibleRows: Int,
    val horizontalSpacing: Dp,
    val verticalSpacing: Dp,
    val cellWidth: Dp,
    val cellHeight: Dp,
    val iconSize: Dp
)

fun computeHomeGridSpec(
    availableWidth: Dp,
    availableHeight: Dp
): HomeGridSpec {
    val columns = when {
        availableWidth >= 720.dp -> 6
        availableWidth >= 520.dp -> 5
        else -> 4
    }
    val horizontalSpacing = if (availableWidth >= 520.dp) 14.dp else 10.dp
    val verticalSpacing = if (availableHeight >= 600.dp) 12.dp else 10.dp
    val totalSpacingW = horizontalSpacing * (columns - 1)
    val cellWidth = ((availableWidth - totalSpacingW) / columns).coerceAtLeast(64.dp)

    val visibleRows = if (availableHeight >= 560.dp) 5 else 4
    val computedRowHeight = ((availableHeight - verticalSpacing * (visibleRows - 1)) / visibleRows)
        .coerceIn(84.dp, 120.dp)

    val iconSize = (cellWidth * 0.52f).coerceIn(40.dp, 46.dp)

    return HomeGridSpec(
        columns = columns,
        visibleRows = visibleRows,
        horizontalSpacing = horizontalSpacing,
        verticalSpacing = verticalSpacing,
        cellWidth = cellWidth,
        cellHeight = computedRowHeight,
        iconSize = iconSize
    )
}

@Immutable
data class GridPlacement(
    val item: HomeWorkspaceItem,
    val col: Int,
    val row: Int,
    val colSpan: Int,
    val rowSpan: Int
)

/**
 * Deterministic 2D grid layout engine supporting both free explicit (gridCol, gridRow) placement
 * and automatic packing for newly added items (gridCol < 0 || gridRow < 0) without overlap.
 */
fun packGridItems(
    items: List<HomeWorkspaceItem>,
    columns: Int
): Pair<List<GridPlacement>, Int> {
    if (items.isEmpty() || columns <= 0) return emptyList<GridPlacement>() to 0

    val occupancy = mutableListOf<BooleanArray>()
    val placements = ArrayList<GridPlacement>(items.size)

    fun ensureRow(row: Int) {
        while (occupancy.size <= row) {
            occupancy.add(BooleanArray(columns))
        }
    }

    fun fitsAt(row: Int, col: Int, colSpan: Int, rowSpan: Int): Boolean {
        if (row < 0 || col < 0 || col + colSpan > columns) return false
        for (r in row until row + rowSpan) {
            ensureRow(r)
            for (c in col until col + colSpan) {
                if (occupancy[r][c]) return false
            }
        }
        return true
    }

    fun markOccupied(row: Int, col: Int, colSpan: Int, rowSpan: Int) {
        for (r in row until row + rowSpan) {
            ensureRow(r)
            for (c in col until col + colSpan) {
                occupancy[r][c] = true
            }
        }
    }

    fun findFirstFreeSlot(colSpan: Int, rowSpan: Int, startRow: Int = 0): Pair<Int, Int> {
        var r = startRow.coerceAtLeast(0)
        while (true) {
            for (c in 0..(columns - colSpan)) {
                if (fitsAt(r, c, colSpan, rowSpan)) {
                    return r to c
                }
            }
            r++
        }
    }

    val sorted = items.sortedBy { it.orderIndex }
    val pinned = sorted.filter { it.gridCol >= 0 && it.gridRow >= 0 }
    val unpinned = sorted.filter { it.gridCol < 0 || it.gridRow < 0 }

    var maxUsedRow = 0

    // 1. Place items that already have explicit (gridCol, gridRow) coordinates first
    for (item in pinned) {
        val cSpan = if (item.type == HomeItemType.FOLDER) 1 else item.colSpan.coerceIn(1, columns)
        val rSpan = if (item.type == HomeItemType.FOLDER) 1 else item.rowSpan.coerceIn(1, 4)
        val desiredCol = item.gridCol.coerceIn(0, (columns - cSpan).coerceAtLeast(0))
        val desiredRow = item.gridRow.coerceAtLeast(0)

        val (placedRow, placedCol) = if (fitsAt(desiredRow, desiredCol, cSpan, rSpan)) {
            desiredRow to desiredCol
        } else {
            findFirstFreeSlot(cSpan, rSpan)
        }

        markOccupied(placedRow, placedCol, cSpan, rSpan)
        placements.add(
            GridPlacement(
                item = item,
                col = placedCol,
                row = placedRow,
                colSpan = cSpan,
                rowSpan = rSpan
            )
        )
        maxUsedRow = maxOf(maxUsedRow, placedRow + rSpan)
    }

    // 2. Pack newly added items into the earliest available empty slots
    for (item in unpinned) {
        val cSpan = if (item.type == HomeItemType.FOLDER) 1 else item.colSpan.coerceIn(1, columns)
        val rSpan = if (item.type == HomeItemType.FOLDER) 1 else item.rowSpan.coerceIn(1, 4)
        val (placedRow, placedCol) = findFirstFreeSlot(cSpan, rSpan)

        markOccupied(placedRow, placedCol, cSpan, rSpan)
        placements.add(
            GridPlacement(
                item = item,
                col = placedCol,
                row = placedRow,
                colSpan = cSpan,
                rowSpan = rSpan
            )
        )
        maxUsedRow = maxOf(maxUsedRow, placedRow + rSpan)
    }

    return placements to maxUsedRow
}
