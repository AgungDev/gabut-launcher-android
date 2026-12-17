package com.ganz.launcher.feature.home

import com.ganz.launcher.core.platform.AppWidgetHostManager
import com.ganz.launcher.feature.home.model.HomeItemType
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import com.ganz.launcher.feature.home.model.packGridItems
import java.util.UUID

/**
 * Pure, testable workspace mutation helpers for modular Home management.
 */
object HomeWorkspaceMutations {

    fun addAppsToPage(
        currentItems: List<HomeWorkspaceItem>,
        packages: List<String>,
        pageIndex: Int
    ): List<HomeWorkspaceItem> {
        if (packages.isEmpty()) return currentItems
        val existingOnPage = currentItems
            .filter { it.type == HomeItemType.APP && it.pageIndex == pageIndex }
            .map { it.packageName }
            .toSet()

        var nextOrder = (currentItems.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val newItems = packages
            .distinct()
            .filter { it !in existingOnPage }
            .map { pkg ->
                HomeWorkspaceItem(
                    id = UUID.randomUUID().toString(),
                    type = HomeItemType.APP,
                    pageIndex = pageIndex,
                    colSpan = 1,
                    rowSpan = 1,
                    orderIndex = nextOrder++,
                    gridCol = -1,
                    gridRow = -1,
                    packageName = pkg
                )
            }
        return currentItems + newItems
    }

    fun createFolder(
        currentItems: List<HomeWorkspaceItem>,
        title: String,
        packages: List<String>,
        pageIndex: Int,
        removeSourceAppItemId: String? = null
    ): List<HomeWorkspaceItem> {
        val sourceItem = removeSourceAppItemId?.let { id -> currentItems.find { it.id == id } }
        val base = if (removeSourceAppItemId != null) {
            currentItems.filterNot { it.id == removeSourceAppItemId }
        } else {
            currentItems
        }
        val nextOrder = (base.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val folder = HomeWorkspaceItem(
            id = UUID.randomUUID().toString(),
            type = HomeItemType.FOLDER,
            pageIndex = pageIndex,
            colSpan = 1,
            rowSpan = 1,
            orderIndex = nextOrder,
            gridCol = sourceItem?.gridCol ?: -1,
            gridRow = sourceItem?.gridRow ?: -1,
            folderTitle = title.trim().ifBlank { "Folder" },
            folderPackages = packages.distinct()
        )
        return base + folder
    }

    fun moveAppItemToFolder(
        currentItems: List<HomeWorkspaceItem>,
        appItemId: String,
        targetFolderId: String
    ): List<HomeWorkspaceItem> {
        val appItem = currentItems.find { it.id == appItemId && it.type == HomeItemType.APP }
            ?: return currentItems
        return currentItems
            .filterNot { it.id == appItemId }
            .map { item ->
                if (item.id == targetFolderId && item.type == HomeItemType.FOLDER) {
                    item.copy(folderPackages = (item.folderPackages + appItem.packageName).distinct())
                } else {
                    item
                }
            }
    }

    fun addAppsToFolder(
        currentItems: List<HomeWorkspaceItem>,
        folderId: String,
        packages: List<String>
    ): List<HomeWorkspaceItem> {
        if (packages.isEmpty()) return currentItems
        return currentItems.map { item ->
            if (item.id == folderId && item.type == HomeItemType.FOLDER) {
                item.copy(folderPackages = (item.folderPackages + packages).distinct())
            } else {
                item
            }
        }
    }

    fun removeAppFromFolder(
        currentItems: List<HomeWorkspaceItem>,
        folderId: String,
        packageName: String
    ): List<HomeWorkspaceItem> {
        return currentItems.map { item ->
            if (item.id == folderId && item.type == HomeItemType.FOLDER) {
                item.copy(folderPackages = item.folderPackages.filterNot { it == packageName })
            } else {
                item
            }
        }
    }

    fun renameFolder(
        currentItems: List<HomeWorkspaceItem>,
        folderId: String,
        newTitle: String
    ): List<HomeWorkspaceItem> {
        val clean = newTitle.trim().ifBlank { "Folder" }
        return currentItems.map { item ->
            if (item.id == folderId && item.type == HomeItemType.FOLDER) {
                item.copy(folderTitle = clean)
            } else {
                item
            }
        }
    }

    fun toggleFolderSize(
        currentItems: List<HomeWorkspaceItem>,
        folderId: String
    ): List<HomeWorkspaceItem> {
        return currentItems.map { item ->
            if (item.id == folderId && item.type == HomeItemType.FOLDER) {
                val isLarge = item.colSpan >= 2 && item.rowSpan >= 2
                item.copy(
                    colSpan = if (isLarge) 1 else 2,
                    rowSpan = if (isLarge) 1 else 2
                )
            } else {
                item
            }
        }
    }

    fun addAppWidget(
        currentItems: List<HomeWorkspaceItem>,
        appWidgetId: Int,
        componentName: String,
        widgetLabel: String,
        colSpan: Int,
        rowSpan: Int,
        pageIndex: Int
    ): List<HomeWorkspaceItem> {
        val nextOrder = (currentItems.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val widgetItem = HomeWorkspaceItem(
            id = UUID.randomUUID().toString(),
            type = HomeItemType.APP_WIDGET,
            pageIndex = pageIndex,
            colSpan = colSpan.coerceIn(1, 6),
            rowSpan = rowSpan.coerceIn(1, 4),
            orderIndex = nextOrder,
            gridCol = -1,
            gridRow = -1,
            appWidgetId = appWidgetId,
            widgetProviderComponent = componentName,
            widgetLabel = widgetLabel
        )
        return currentItems + widgetItem
    }

    fun addClockWidget(
        currentItems: List<HomeWorkspaceItem>,
        pageIndex: Int
    ): List<HomeWorkspaceItem> {
        val nextOrder = (currentItems.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val clockItem = HomeWorkspaceItem(
            id = UUID.randomUUID().toString(),
            type = HomeItemType.CLOCK_WIDGET,
            pageIndex = pageIndex,
            colSpan = 2,
            rowSpan = 1,
            orderIndex = nextOrder,
            gridCol = -1,
            gridRow = -1,
            widgetLabel = "Jam & Tanggal"
        )
        return currentItems + clockItem
    }

    fun addFavoritesWidget(
        currentItems: List<HomeWorkspaceItem>,
        pageIndex: Int
    ): List<HomeWorkspaceItem> {
        val nextOrder = (currentItems.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val favItem = HomeWorkspaceItem(
            id = UUID.randomUUID().toString(),
            type = HomeItemType.FAVORITES_WIDGET,
            pageIndex = pageIndex,
            colSpan = 2,
            rowSpan = 1,
            orderIndex = nextOrder,
            gridCol = -1,
            gridRow = -1,
            widgetLabel = "Aplikasi Favorit"
        )
        return currentItems + favItem
    }

    fun addRecentsWidget(
        currentItems: List<HomeWorkspaceItem>,
        pageIndex: Int
    ): List<HomeWorkspaceItem> {
        val nextOrder = (currentItems.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val recentsItem = HomeWorkspaceItem(
            id = UUID.randomUUID().toString(),
            type = HomeItemType.RECENTS_WIDGET,
            pageIndex = pageIndex,
            colSpan = 4,
            rowSpan = 1,
            orderIndex = nextOrder,
            gridCol = -1,
            gridRow = -1,
            widgetLabel = "Aplikasi Terbaru"
        )
        return currentItems + recentsItem
    }

    fun addLockScreenWidget(
        currentItems: List<HomeWorkspaceItem>,
        pageIndex: Int
    ): List<HomeWorkspaceItem> {
        val nextOrder = (currentItems.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val lockItem = HomeWorkspaceItem(
            id = UUID.randomUUID().toString(),
            type = HomeItemType.LOCK_SCREEN_WIDGET,
            pageIndex = pageIndex,
            colSpan = 2,
            rowSpan = 1,
            orderIndex = nextOrder,
            gridCol = -1,
            gridRow = -1,
            widgetLabel = "Kunci Layar"
        )
        return currentItems + lockItem
    }

    fun addPerformanceWidget(
        currentItems: List<HomeWorkspaceItem>,
        pageIndex: Int
    ): List<HomeWorkspaceItem> {
        val nextOrder = (currentItems.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val perfItem = HomeWorkspaceItem(
            id = UUID.randomUUID().toString(),
            type = HomeItemType.PERFORMANCE_WIDGET,
            pageIndex = pageIndex,
            colSpan = 2,
            rowSpan = 1,
            orderIndex = nextOrder,
            gridCol = -1,
            gridRow = -1,
            widgetLabel = "Cek Performa"
        )
        return currentItems + perfItem
    }

    fun resizeItem(
        currentItems: List<HomeWorkspaceItem>,
        itemId: String,
        newColSpan: Int,
        newRowSpan: Int,
        columns: Int = 4
    ): List<HomeWorkspaceItem> {
        val target = currentItems.find { it.id == itemId } ?: return currentItems
        // Recents widget is fixed at 4x1 and cannot be resized
        if (target.type == HomeItemType.RECENTS_WIDGET) return currentItems

        val safeColSpan = newColSpan.coerceIn(1, columns.coerceAtLeast(1))
        val safeRowSpan = newRowSpan.coerceIn(1, 4)

        val pageItems = currentItems.filter { it.pageIndex == target.pageIndex }
        val (placements, _) = packGridItems(pageItems, columns)
        val currentPlacement = placements.find { it.item.id == itemId }
        val clampedCol = (currentPlacement?.col ?: target.gridCol.coerceAtLeast(0))
            .coerceIn(0, (columns - safeColSpan).coerceAtLeast(0))
        val targetRow = (currentPlacement?.row ?: target.gridRow.coerceAtLeast(0)).coerceAtLeast(0)

        val resizedList = currentItems.map { item ->
            if (item.id == itemId) {
                item.copy(
                    colSpan = safeColSpan,
                    rowSpan = safeRowSpan,
                    gridCol = clampedCol,
                    gridRow = targetRow
                )
            } else {
                item
            }
        }
        return resolvePageCollisions(
            allItems = resizedList,
            pageIndex = target.pageIndex,
            priorityItemId = itemId,
            columns = columns
        )
    }

    /**
     * Moves any Home item (app, folder, or widget) to a target (targetCol, targetRow) on its page.
     * - Drops directly onto empty slots.
     * - Cleanly swaps positions when dropped onto a single item of matching dimensions.
     * - Relocates any colliding items to the nearest open cells while keeping untouched items fixed.
     */
    fun moveItemToCell(
        currentItems: List<HomeWorkspaceItem>,
        itemId: String,
        targetCol: Int,
        targetRow: Int,
        columns: Int
    ): List<HomeWorkspaceItem> {
        val target = currentItems.find { it.id == itemId } ?: return currentItems
        val pageIndex = target.pageIndex
        val pageItems = currentItems.filter { it.pageIndex == pageIndex }
        val (placements, _) = packGridItems(pageItems, columns)

        val placementMap = placements.associateBy { it.item.id }
        val currentPlacement = placementMap[itemId] ?: return currentItems

        val cSpan = currentPlacement.colSpan.coerceIn(1, columns)
        val rSpan = currentPlacement.rowSpan.coerceIn(1, 4)
        val clampedCol = targetCol.coerceIn(0, (columns - cSpan).coerceAtLeast(0))
        val clampedRow = targetRow.coerceAtLeast(0)

        if (clampedCol == currentPlacement.col && clampedRow == currentPlacement.row &&
            target.gridCol == clampedCol && target.gridRow == clampedRow
        ) {
            return currentItems
        }

        // Materialize explicit (col, row) for all items on this page so non-colliding items stay anchored
        val materializedPage = pageItems.map { item ->
            val p = placementMap[item.id]
            if (p != null) item.copy(gridCol = p.col, gridRow = p.row) else item
        }

        // Find items overlapping the destination rectangle
        val overlapping = placements.filter { other ->
            other.item.id != itemId &&
                rectsOverlap(
                    clampedCol, clampedRow, cSpan, rSpan,
                    other.col, other.row, other.colSpan, other.rowSpan
                )
        }

        val updatedPage = if (
            overlapping.size == 1 &&
            overlapping.first().colSpan == cSpan &&
            overlapping.first().rowSpan == rSpan
        ) {
            // Direct 1-to-1 swap for matching sizes (e.g., app <-> app or app <-> 1x1 folder)
            val otherId = overlapping.first().item.id
            materializedPage.map { item ->
                when (item.id) {
                    itemId -> item.copy(gridCol = clampedCol, gridRow = clampedRow)
                    otherId -> item.copy(gridCol = currentPlacement.col, gridRow = currentPlacement.row)
                    else -> item
                }
            }
        } else {
            val overlappingIds = overlapping.map { it.item.id }.toSet()
            materializedPage.map { item ->
                when (item.id) {
                    itemId -> item.copy(gridCol = clampedCol, gridRow = clampedRow)
                    in overlappingIds -> item.copy(gridCol = -1, gridRow = -1)
                    else -> item
                }
            }
        }

        val merged = currentItems.map { item ->
            if (item.pageIndex == pageIndex) {
                updatedPage.firstOrNull { it.id == item.id } ?: item
            } else {
                item
            }
        }

        return resolvePageCollisions(
            allItems = merged,
            pageIndex = pageIndex,
            priorityItemId = itemId,
            columns = columns
        )
    }

    private fun resolvePageCollisions(
        allItems: List<HomeWorkspaceItem>,
        pageIndex: Int,
        priorityItemId: String,
        columns: Int
    ): List<HomeWorkspaceItem> {
        val pageItems = allItems.filter { it.pageIndex == pageIndex }
        // Give priority item lowest order temporarily for packing resolution so it wins its target slot
        val prioritized = pageItems.sortedWith(
            compareBy<HomeWorkspaceItem> { if (it.id == priorityItemId) 0 else 1 }
                .thenBy { it.orderIndex }
        )
        val (resolvedPlacements, _) = packGridItems(prioritized, columns)
        val resolvedById = resolvedPlacements.associateBy { it.item.id }

        return allItems.map { item ->
            if (item.pageIndex == pageIndex) {
                resolvedById[item.id]?.let { p ->
                    item.copy(gridCol = p.col, gridRow = p.row)
                } ?: item
            } else {
                item
            }
        }
    }

    private fun rectsOverlap(
        c1: Int, r1: Int, w1: Int, h1: Int,
        c2: Int, r2: Int, w2: Int, h2: Int
    ): Boolean {
        return c1 < c2 + w2 && c1 + w1 > c2 && r1 < r2 + h2 && r1 + h1 > r2
    }

    fun moveItemOrder(
        currentItems: List<HomeWorkspaceItem>,
        itemId: String,
        delta: Int
    ): List<HomeWorkspaceItem> {
        val target = currentItems.find { it.id == itemId } ?: return currentItems
        val samePage = currentItems
            .filter { it.pageIndex == target.pageIndex }
            .sortedBy { it.orderIndex }
            .toMutableList()

        val oldIdx = samePage.indexOfFirst { it.id == itemId }
        if (oldIdx < 0) return currentItems
        val newIdx = (oldIdx + delta).coerceIn(0, samePage.lastIndex)
        if (newIdx == oldIdx) return currentItems

        val moved = samePage.removeAt(oldIdx)
        samePage.add(newIdx, moved)

        val reindexedIds = samePage.mapIndexed { idx, item -> item.id to idx }.toMap()
        return currentItems.map { item ->
            reindexedIds[item.id]?.let { newOrder ->
                item.copy(orderIndex = newOrder, gridCol = -1, gridRow = -1)
            } ?: item
        }
    }

    fun moveItemToPage(
        currentItems: List<HomeWorkspaceItem>,
        itemId: String,
        targetPageIndex: Int
    ): List<HomeWorkspaceItem> {
        val nextOrder = (currentItems.filter { it.pageIndex == targetPageIndex }.maxOfOrNull { it.orderIndex } ?: -1) + 1
        return currentItems.map { item ->
            if (item.id == itemId) {
                item.copy(
                    pageIndex = targetPageIndex.coerceAtLeast(0),
                    orderIndex = nextOrder,
                    gridCol = -1,
                    gridRow = -1
                )
            } else {
                item
            }
        }
    }

    fun removeItem(
        currentItems: List<HomeWorkspaceItem>,
        itemId: String,
        appWidgetHostManager: AppWidgetHostManager
    ): List<HomeWorkspaceItem> {
        val target = currentItems.find { it.id == itemId }
        if (target?.type == HomeItemType.APP_WIDGET && target.appWidgetId >= 0) {
            appWidgetHostManager.deleteAppWidgetId(target.appWidgetId)
        }
        return currentItems.filterNot { it.id == itemId }
    }
}
