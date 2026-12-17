package com.ganz.launcher.feature.home

import androidx.compose.ui.unit.dp
import com.ganz.launcher.feature.home.model.HomeItemType
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import com.ganz.launcher.feature.home.model.computeHomeGridSpec
import com.ganz.launcher.feature.home.model.packGridItems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeWorkspaceTest {

    @Test
    fun computeHomeGridSpec_adaptsColumnsResponsively() {
        assertEquals(4, computeHomeGridSpec(360.dp, 700.dp).columns)
        assertEquals(5, computeHomeGridSpec(560.dp, 700.dp).columns)
        assertEquals(6, computeHomeGridSpec(800.dp, 700.dp).columns)
    }

    @Test
    fun packGridItems_packsMixedWidgetsAndAppsWithoutOverlap() {
        val items = listOf(
            HomeWorkspaceItem(id = "w1", type = HomeItemType.APP_WIDGET, colSpan = 2, rowSpan = 2, orderIndex = 0),
            HomeWorkspaceItem(id = "a1", type = HomeItemType.APP, colSpan = 1, rowSpan = 1, orderIndex = 1, packageName = "pkg.a"),
            HomeWorkspaceItem(id = "a2", type = HomeItemType.APP, colSpan = 1, rowSpan = 1, orderIndex = 2, packageName = "pkg.b"),
            HomeWorkspaceItem(id = "f1", type = HomeItemType.FOLDER, colSpan = 2, rowSpan = 2, orderIndex = 3, folderTitle = "Work"),
            HomeWorkspaceItem(id = "w2", type = HomeItemType.APP_WIDGET, colSpan = 4, rowSpan = 2, orderIndex = 4)
        )

        val (placements, totalRows) = packGridItems(items, columns = 4)

        assertEquals(5, placements.size)
        assertEquals(4, totalRows)

        val pW1 = placements.first { it.item.id == "w1" }
        assertEquals(0, pW1.col)
        assertEquals(0, pW1.row)

        val pA1 = placements.first { it.item.id == "a1" }
        assertEquals(2, pA1.col)
        assertEquals(0, pA1.row)

        val pA2 = placements.first { it.item.id == "a2" }
        assertEquals(3, pA2.col)
        assertEquals(0, pA2.row)

        val pF1 = placements.first { it.item.id == "f1" }
        assertEquals(2, pF1.col)
        assertEquals(1, pF1.row)
        // All folders are strictly packed as 1x1 regardless of legacy persisted spans
        assertEquals(1, pF1.colSpan)
        assertEquals(1, pF1.rowSpan)

        val pW2 = placements.first { it.item.id == "w2" }
        assertEquals(0, pW2.col)
        assertEquals(2, pW2.row)
    }

    @Test
    fun folderMutations_createMoveRenameRemoveAndResize() {
        var items = HomeWorkspaceMutations.addAppsToPage(emptyList(), listOf("pkg.1", "pkg.2"), pageIndex = 0)
        assertEquals(2, items.size)

        items = HomeWorkspaceMutations.createFolder(items, "Sosial", listOf("pkg.3"), pageIndex = 0)
        val folder = items.first { it.type == HomeItemType.FOLDER }
        assertEquals("Sosial", folder.folderTitle)
        assertEquals(listOf("pkg.3"), folder.folderPackages)

        val app1 = items.first { it.packageName == "pkg.1" }
        items = HomeWorkspaceMutations.moveAppItemToFolder(items, app1.id, folder.id)
        assertFalse(items.any { it.id == app1.id })

        val updatedFolder = items.first { it.id == folder.id }
        assertEquals(listOf("pkg.3", "pkg.1"), updatedFolder.folderPackages)

        items = HomeWorkspaceMutations.renameFolder(items, folder.id, "Komunikasi")
        assertEquals("Komunikasi", items.first { it.id == folder.id }.folderTitle)

        // Folders are fixed at 1x1 and cannot be resized above 1x1
        items = HomeWorkspaceMutations.toggleFolderSize(items, folder.id)
        assertEquals(1, items.first { it.id == folder.id }.colSpan)
        assertEquals(1, items.first { it.id == folder.id }.rowSpan)

        items = HomeWorkspaceMutations.resizeItem(items, folder.id, newColSpan = 2, newRowSpan = 2, columns = 4)
        assertEquals(1, items.first { it.id == folder.id }.colSpan)
        assertEquals(1, items.first { it.id == folder.id }.rowSpan)

        items = HomeWorkspaceMutations.removeAppFromFolder(items, folder.id, "pkg.3")
        assertEquals(listOf("pkg.1"), items.first { it.id == folder.id }.folderPackages)
    }

    @Test
    fun widgetResizeAndPageMove_updatesSpansAndPageIndex() {
        var items = HomeWorkspaceMutations.addAppWidget(
            currentItems = emptyList(),
            appWidgetId = 42,
            componentName = "com.example/.Widget",
            widgetLabel = "Jam",
            colSpan = 2,
            rowSpan = 1,
            pageIndex = 0
        )
        val widgetId = items.first().id

        items = HomeWorkspaceMutations.resizeItem(items, widgetId, newColSpan = 4, newRowSpan = 3)
        assertEquals(4, items.first().colSpan)
        assertEquals(3, items.first().rowSpan)

        items = HomeWorkspaceMutations.moveItemToPage(items, widgetId, targetPageIndex = 2)
        assertEquals(2, items.first().pageIndex)
        assertTrue(items.first().appWidgetId == 42)
    }

    @Test
    fun moveItemToCell_movesToEmptySlotAndSwapsMatchingSizes() {
        var items = HomeWorkspaceMutations.addAppsToPage(emptyList(), listOf("pkg.a", "pkg.b"), pageIndex = 0)
        val appA = items.first { it.packageName == "pkg.a" }
        val appB = items.first { it.packageName == "pkg.b" }

        // Move appA freely to bottom-right cell (col=3, row=4)
        items = HomeWorkspaceMutations.moveItemToCell(items, appA.id, targetCol = 3, targetRow = 4, columns = 4)
        val movedA = items.first { it.id == appA.id }
        val stayedB = items.first { it.id == appB.id }
        assertEquals(3, movedA.gridCol)
        assertEquals(4, movedA.gridRow)
        assertEquals(1, stayedB.gridCol)
        assertEquals(0, stayedB.gridRow)

        // Drop appA onto appB -> swaps cleanly
        items = HomeWorkspaceMutations.moveItemToCell(items, appA.id, targetCol = 1, targetRow = 0, columns = 4)
        val swappedA = items.first { it.id == appA.id }
        val swappedB = items.first { it.id == appB.id }
        assertEquals(1, swappedA.gridCol)
        assertEquals(0, swappedA.gridRow)
        assertEquals(3, swappedB.gridCol)
        assertEquals(4, swappedB.gridRow)
    }

    @Test
    fun moveItemToCell_relocatesCollidingItemsWhenMovingWidget() {
        var items = HomeWorkspaceMutations.addAppsToPage(emptyList(), listOf("pkg.a"), pageIndex = 0)
        items = HomeWorkspaceMutations.addAppWidget(
            currentItems = items,
            appWidgetId = 10,
            componentName = "com.example/.W",
            widgetLabel = "Widget",
            colSpan = 2,
            rowSpan = 2,
            pageIndex = 0
        )
        val appA = items.first { it.type == HomeItemType.APP }
        val widget = items.first { it.type == HomeItemType.APP_WIDGET }

        // Move 2x2 widget onto (0, 0) where appA sits -> widget gets (0, 0), appA shifts cleanly without overlap
        items = HomeWorkspaceMutations.moveItemToCell(items, widget.id, targetCol = 0, targetRow = 0, columns = 4)
        val movedWidget = items.first { it.id == widget.id }
        val shiftedApp = items.first { it.id == appA.id }
        assertEquals(0, movedWidget.gridCol)
        assertEquals(0, movedWidget.gridRow)
        assertFalse(shiftedApp.gridCol < 2 && shiftedApp.gridRow < 2)
    }

    @Test
    fun clockWidget_canBeAddedMovedResizedAndRemoved() {
        var items = HomeWorkspaceMutations.addClockWidget(emptyList(), pageIndex = 0)
        assertEquals(1, items.size)
        val clock = items.first()
        assertEquals(HomeItemType.CLOCK_WIDGET, clock.type)
        assertEquals(2, clock.colSpan)
        assertEquals(1, clock.rowSpan)

        items = HomeWorkspaceMutations.moveItemToCell(items, clock.id, targetCol = 2, targetRow = 1, columns = 4)
        assertEquals(2, items.first().gridCol)
        assertEquals(1, items.first().gridRow)

        items = HomeWorkspaceMutations.resizeItem(items, clock.id, newColSpan = 3, newRowSpan = 2, columns = 4)
        assertEquals(3, items.first().colSpan)
        assertEquals(2, items.first().rowSpan)
        assertEquals(1, items.first().gridCol) // clamped from 2 to 4 - 3 = 1
    }

    @Test
    fun favoritesWidget_defaultsTo2x1AndCanBeMovedAndResized() {
        var items = HomeWorkspaceMutations.addFavoritesWidget(emptyList(), pageIndex = 0)
        assertEquals(1, items.size)
        val favorites = items.first()
        assertEquals(HomeItemType.FAVORITES_WIDGET, favorites.type)
        assertEquals(2, favorites.colSpan)
        assertEquals(1, favorites.rowSpan)

        items = HomeWorkspaceMutations.moveItemToCell(items, favorites.id, targetCol = 2, targetRow = 1, columns = 4)
        assertEquals(2, items.first().gridCol)
        assertEquals(1, items.first().gridRow)

        items = HomeWorkspaceMutations.resizeItem(items, favorites.id, newColSpan = 4, newRowSpan = 2, columns = 4)
        assertEquals(4, items.first().colSpan)
        assertEquals(2, items.first().rowSpan)
        assertEquals(0, items.first().gridCol)
    }

    @Test
    fun recentsWidget_isFixed4x1CannotBeResizedButCanMove() {
        var items = HomeWorkspaceMutations.addRecentsWidget(emptyList(), pageIndex = 0)
        assertEquals(1, items.size)
        val recents = items.first()
        assertEquals(HomeItemType.RECENTS_WIDGET, recents.type)
        assertEquals(4, recents.colSpan)
        assertEquals(1, recents.rowSpan)

        // Resize attempts must be ignored (fixed 4x1)
        items = HomeWorkspaceMutations.resizeItem(items, recents.id, newColSpan = 2, newRowSpan = 2, columns = 4)
        assertEquals(4, items.first().colSpan)
        assertEquals(1, items.first().rowSpan)

        // Repositioning to another row and page works normally
        items = HomeWorkspaceMutations.moveItemToCell(items, recents.id, targetCol = 0, targetRow = 3, columns = 4)
        assertEquals(0, items.first().gridCol)
        assertEquals(3, items.first().gridRow)

        items = HomeWorkspaceMutations.moveItemToPage(items, recents.id, targetPageIndex = 1)
        assertEquals(1, items.first().pageIndex)
    }

    @Test
    fun lockScreenWidget_defaultsTo2x1AndCanBeMovedAndResized() {
        var items = HomeWorkspaceMutations.addLockScreenWidget(emptyList(), pageIndex = 0)
        assertEquals(1, items.size)
        val lock = items.first()
        assertEquals(HomeItemType.LOCK_SCREEN_WIDGET, lock.type)
        assertEquals(2, lock.colSpan)
        assertEquals(1, lock.rowSpan)

        items = HomeWorkspaceMutations.moveItemToCell(items, lock.id, targetCol = 2, targetRow = 1, columns = 4)
        assertEquals(2, items.first().gridCol)
        assertEquals(1, items.first().gridRow)

        items = HomeWorkspaceMutations.resizeItem(items, lock.id, newColSpan = 4, newRowSpan = 1, columns = 4)
        assertEquals(4, items.first().colSpan)
        assertEquals(1, items.first().rowSpan)
        assertEquals(0, items.first().gridCol)
    }

    @Test
    fun performanceWidget_defaultsTo2x1AndCanBeMovedAndResized() {
        var items = HomeWorkspaceMutations.addPerformanceWidget(emptyList(), pageIndex = 0)
        assertEquals(1, items.size)
        val perf = items.first()
        assertEquals(HomeItemType.PERFORMANCE_WIDGET, perf.type)
        assertEquals(2, perf.colSpan)
        assertEquals(1, perf.rowSpan)

        items = HomeWorkspaceMutations.moveItemToCell(items, perf.id, targetCol = 2, targetRow = 0, columns = 4)
        assertEquals(2, items.first().gridCol)
        assertEquals(0, items.first().gridRow)

        items = HomeWorkspaceMutations.resizeItem(items, perf.id, newColSpan = 4, newRowSpan = 1, columns = 4)
        assertEquals(4, items.first().colSpan)
        assertEquals(1, items.first().rowSpan)
        assertEquals(0, items.first().gridCol)
    }
}
