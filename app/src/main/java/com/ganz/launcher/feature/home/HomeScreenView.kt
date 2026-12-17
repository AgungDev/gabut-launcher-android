package com.ganz.launcher.feature.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import android.annotation.SuppressLint
import android.os.Build
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.ganz.launcher.core.design.theme.backdropBlurCompat
import com.ganz.launcher.core.platform.AppIconCache
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.AppWidgetHostManager
import com.ganz.launcher.core.platform.InstalledWidgetOption
import com.ganz.launcher.core.platform.LockScheduleState
import com.ganz.launcher.core.platform.PinnedFavorites
import com.ganz.launcher.feature.home.components.HomeDockBar
import com.ganz.launcher.feature.home.components.HomeEditActionBar
import com.ganz.launcher.feature.home.components.HomeHeaderBar
import com.ganz.launcher.feature.home.components.HomePageIndicator
import com.ganz.launcher.feature.home.components.HomeWidgetResizeHud
import com.ganz.launcher.feature.home.components.HomeWorkspaceGrid
import com.ganz.launcher.feature.home.dialogs.AppPickerDialog
import com.ganz.launcher.feature.home.dialogs.AppWidgetPickerDialog
import com.ganz.launcher.feature.home.dialogs.FolderOverlayDialog
import com.ganz.launcher.feature.home.dialogs.HomeItemActionDialog
import com.ganz.launcher.feature.home.model.HomeItemType
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import com.ganz.launcher.feature.home.model.computeHomeGridSpec
import com.ganz.launcher.feature.home.widgets.favorites.FavoritesOverlayDialog
import com.ganz.launcher.feature.home.widgets.lockscreen.LockScheduleDialog
import com.ganz.launcher.feature.home.widgets.performance.PerformanceDetailDialog
import kotlinx.coroutines.launch

private enum class TouchGestureMode {
    IDLE,
    APP_DRAWER,
    NOTIFICATION_SHADE
}

private enum class AppPickerMode {
    ADD_APPS_TO_HOME,
    CREATE_NEW_FOLDER,
    CREATE_FOLDER_FROM_APP,
    ADD_APPS_TO_FOLDER,
    MANAGE_FAVORITES
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreenView(
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    installedApps: List<AppInfo>,
    favoritePackageNames: Set<String> = emptySet(),
    recentPackageNames: List<String> = emptyList(),
    homeItems: List<HomeWorkspaceItem>,
    lockScheduleState: LockScheduleState = LockScheduleState(),
    isDeviceAdminActive: Boolean = false,
    appWidgetHostManager: AppWidgetHostManager,
    appIconCache: AppIconCache,
    onSaveHomeItems: (List<HomeWorkspaceItem>) -> Unit,
    onRequestAddAppWidget: (InstalledWidgetOption, Int) -> Unit,
    onRequestDeviceAdmin: () -> Unit = {},
    onScheduleLock: (hour: Int, minute: Int) -> Unit = { _, _ -> },
    onCancelLockSchedule: () -> Unit = {},
    onLockNow: () -> Unit = {},
    onLockCountdownExpired: () -> Unit = {},
    onOpenAppDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onSetFavorites: (Set<String>) -> Unit = {},
    onRemoveFavorite: (String) -> Unit = {},
    getDrawerProgress: (() -> Float)? = null,
    onInteractiveDragStart: (() -> Unit)? = null,
    onInteractiveDrag: ((Float) -> Unit)? = null,
    onInteractiveDragEnd: ((Float) -> Unit)? = null,
    onExpandNotificationShade: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val appsByPackage = remember(installedApps) {
        installedApps.associateBy { it.packageName }
    }

    val pinnedFavoritePackages = remember(installedApps) {
        PinnedFavorites.getInstalledPinnedPackages(installedApps)
    }

    val favoriteApps = remember(installedApps, favoritePackageNames, appsByPackage) {
        PinnedFavorites.resolveOrderedFavoriteApps(
            installedApps = installedApps,
            userFavorites = favoritePackageNames,
            appsByPackage = appsByPackage
        )
    }

    val recentApps = remember(installedApps, recentPackageNames, appsByPackage) {
        val mapped = recentPackageNames.mapNotNull { appsByPackage[it] }.distinctBy { it.packageName }
        if (mapped.isNotEmpty()) mapped else installedApps.take(8)
    }

    var isEditMode by remember { mutableStateOf(false) }
    var isDraggingItem by remember { mutableStateOf(false) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var selectedResizeItemId by remember { mutableStateOf<String?>(null) }
    var actionDialogItemId by remember { mutableStateOf<String?>(null) }

    var showWidgetPicker by remember { mutableStateOf(false) }
    var showFavoritesOverlay by remember { mutableStateOf(false) }
    var showPerformanceDialog by remember { mutableStateOf(false) }
    var showLockScheduleDialog by remember { mutableStateOf(false) }
    var appPickerMode by remember { mutableStateOf<AppPickerMode?>(null) }
    var appPickerTargetId by remember { mutableStateOf<String?>(null) }

    val openFolder = remember(homeItems, openFolderId) {
        openFolderId?.let { id -> homeItems.find { it.id == id && it.type == HomeItemType.FOLDER } }
    }
    val selectedResizeItem = remember(homeItems, selectedResizeItemId) {
        selectedResizeItemId?.let { id -> homeItems.find { it.id == id } }
    }
    val actionDialogItem = remember(homeItems, actionDialogItemId) {
        actionDialogItemId?.let { id -> homeItems.find { it.id == id } }
    }

    // Dynamic page count: always at least 1 page; adds 1 blank trailing page during edit mode
    val highestUsedPage = remember(homeItems) {
        homeItems.maxOfOrNull { it.pageIndex } ?: 0
    }
    val pageCount = remember(highestUsedPage, isEditMode) {
        val base = (highestUsedPage + 1).coerceAtLeast(1)
        if (isEditMode) (base + 1).coerceAtMost(5) else base
    }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })

    LaunchedEffect(pageCount) {
        if (pagerState.currentPage >= pageCount) {
            pagerState.scrollToPage((pageCount - 1).coerceAtLeast(0))
        }
    }

    BackHandler(
        enabled = openFolder != null ||
            showFavoritesOverlay ||
            showPerformanceDialog ||
            showLockScheduleDialog ||
            selectedResizeItem != null ||
            isEditMode
    ) {
        when {
            openFolder != null -> openFolderId = null
            showFavoritesOverlay -> showFavoritesOverlay = false
            showPerformanceDialog -> showPerformanceDialog = false
            showLockScheduleDialog -> showLockScheduleDialog = false
            selectedResizeItem != null -> selectedResizeItemId = null
            isEditMode -> isEditMode = false
        }
    }

    val homeNestedScrollConnection = remember(
        pagerState,
        getDrawerProgress,
        onOpenAppDrawer,
        onExpandNotificationShade,
        onInteractiveDragStart,
        onInteractiveDrag,
        onInteractiveDragEnd,
        isEditMode,
        isDraggingItem,
        openFolderId,
        showFavoritesOverlay,
        showPerformanceDialog,
        showLockScheduleDialog
    ) {
        object : NestedScrollConnection {
            private var gestureMode = TouchGestureMode.IDLE
            private var accumulatedDownDrag = 0f

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (
                    openFolderId != null ||
                    showFavoritesOverlay ||
                    showPerformanceDialog ||
                    showLockScheduleDialog ||
                    isDraggingItem
                ) return Offset.Zero
                if (source == NestedScrollSource.UserInput) {
                    val absX = kotlin.math.abs(available.x)
                    val absY = kotlin.math.abs(available.y)

                    if (pagerState.isScrollInProgress || absX > 2f || absX >= absY) {
                        if (gestureMode == TouchGestureMode.APP_DRAWER) {
                            gestureMode = TouchGestureMode.IDLE
                            onInteractiveDragEnd?.invoke(0f)
                        } else {
                            gestureMode = TouchGestureMode.IDLE
                        }
                        accumulatedDownDrag = 0f
                    } else {
                        if (gestureMode == TouchGestureMode.IDLE) {
                            if (available.y < -5f && absY > absX * 2.5f) {
                                gestureMode = TouchGestureMode.APP_DRAWER
                                onInteractiveDragStart?.invoke()
                            } else if (available.y > 5f && absY > absX * 2.5f) {
                                val isAppDrawerActive = (getDrawerProgress?.invoke() ?: 0f) > 0.01f
                                gestureMode = if (isAppDrawerActive) TouchGestureMode.APP_DRAWER else TouchGestureMode.NOTIFICATION_SHADE
                                if (gestureMode == TouchGestureMode.APP_DRAWER) {
                                    onInteractiveDragStart?.invoke()
                                }
                            }
                        }

                        when (gestureMode) {
                            TouchGestureMode.APP_DRAWER -> {
                                accumulatedDownDrag = 0f
                                onInteractiveDrag?.invoke(available.y)
                                return Offset(0f, available.y)
                            }
                            TouchGestureMode.NOTIFICATION_SHADE -> {
                                if (available.y > 0f) {
                                    accumulatedDownDrag += available.y
                                    if (accumulatedDownDrag > 350f) {
                                        accumulatedDownDrag = 0f
                                        onExpandNotificationShade?.invoke()
                                    }
                                }
                            }
                            TouchGestureMode.IDLE -> {
                                accumulatedDownDrag = 0f
                            }
                        }
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (gestureMode == TouchGestureMode.APP_DRAWER) {
                    gestureMode = TouchGestureMode.IDLE
                    accumulatedDownDrag = 0f
                    onInteractiveDragEnd?.invoke(available.y)
                    return available
                }
                return super.onPreFling(available)
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                val wasAppDrawer = (gestureMode == TouchGestureMode.APP_DRAWER)
                val flingY = available.y
                gestureMode = TouchGestureMode.IDLE
                accumulatedDownDrag = 0f
                if (wasAppDrawer) {
                    onInteractiveDragEnd?.invoke(flingY)
                }
                return super.onPostFling(consumed, available)
            }
        }
    }

    val blurRadius by animateDpAsState(
        targetValue = if (
            openFolder != null ||
            showFavoritesOverlay ||
            showPerformanceDialog ||
            showLockScheduleDialog
        ) 18.dp else 0.dp,
        animationSpec = tween(durationMillis = 220),
        label = "home_backdrop_blur"
    )

    var lastComputedColumns by remember { mutableIntStateOf(4) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Main Home Layer (smoothly blurs on API 31+ when Folder Overlay opens)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .backdropBlurCompat(blurRadius)
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (selectedResizeItemId != null) {
                            selectedResizeItemId = null
                        }
                    },
                    onLongClick = {
                        isEditMode = true
                    }
                )
                .nestedScroll(homeNestedScrollConnection)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topPadding + 6.dp, bottom = bottomPadding + 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HomeHeaderBar(
                    isEditMode = isEditMode,
                    isResizing = selectedResizeItem != null,
                    onExitEditMode = {
                        isEditMode = false
                        selectedResizeItemId = null
                    }
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Responsive Multi-Page Modular Workspace
                @SuppressLint("UnusedBoxWithConstraintsScope")
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val containerWidth = maxWidth
                    val containerHeight = maxHeight
                    val gridSpec = remember(containerWidth, containerHeight) {
                        computeHomeGridSpec(
                            availableWidth = (containerWidth - 32.dp).coerceAtLeast(240.dp),
                            availableHeight = (containerHeight - 16.dp).coerceAtLeast(240.dp)
                        )
                    }
                    SideEffect {
                        lastComputedColumns = gridSpec.columns
                    }

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        userScrollEnabled = selectedResizeItem == null && !isDraggingItem
                    ) { pageIndex ->
                        val pageItems = remember(homeItems, pageIndex) {
                            homeItems.filter { it.pageIndex == pageIndex }
                        }

                        HomeWorkspaceGrid(
                            items = pageItems,
                            gridSpec = gridSpec,
                            appsByPackage = appsByPackage,
                            favoriteApps = favoriteApps,
                            recentApps = recentApps,
                            lockScheduleState = lockScheduleState,
                            isDeviceAdminActive = isDeviceAdminActive,
                            appWidgetHostManager = appWidgetHostManager,
                            isEditMode = isEditMode,
                            isFirstAndOnlyEmptyPage = homeItems.isEmpty() && pageIndex == 0,
                            selectedResizeItemId = selectedResizeItemId,
                            onActivateEditMode = { isEditMode = true },
                            onDraggingStateChanged = { dragging -> isDraggingItem = dragging },
                            onMoveItemToCell = { movedItem, targetCol, targetRow ->
                                onSaveHomeItems(
                                    HomeWorkspaceMutations.moveItemToCell(
                                        currentItems = homeItems,
                                        itemId = movedItem.id,
                                        targetCol = targetCol,
                                        targetRow = targetRow,
                                        columns = gridSpec.columns
                                    )
                                )
                            },
                            onLaunchApp = onLaunchApp,
                            onOpenFolder = { folder -> openFolderId = folder.id },
                            onOpenFavorites = { showFavoritesOverlay = true },
                            onOpenPerformanceDetail = { showPerformanceDialog = true },
                            onOpenLockScheduleDialog = { showLockScheduleDialog = true },
                            onQuickLockNow = onLockNow,
                            onCancelLockSchedule = onCancelLockSchedule,
                            onLockCountdownExpired = onLockCountdownExpired,
                            onLongClickItem = { item ->
                                isEditMode = true
                                actionDialogItemId = item.id
                            },
                            onSelectResizeItem = { item ->
                                selectedResizeItemId = if (selectedResizeItemId == item.id) null else item.id
                            },
                            onResizeItem = { item, newCol, newRow ->
                                onSaveHomeItems(
                                    HomeWorkspaceMutations.resizeItem(
                                        currentItems = homeItems,
                                        itemId = item.id,
                                        newColSpan = newCol,
                                        newRowSpan = newRow,
                                        columns = gridSpec.columns
                                    )
                                )
                            },
                            onToggleFolderSize = { folder ->
                                onSaveHomeItems(
                                    HomeWorkspaceMutations.toggleFolderSize(homeItems, folder.id)
                                )
                            },
                            onRemoveItem = { item ->
                                if (selectedResizeItemId == item.id) selectedResizeItemId = null
                                if (openFolderId == item.id) openFolderId = null
                                onSaveHomeItems(
                                    HomeWorkspaceMutations.removeItem(homeItems, item.id, appWidgetHostManager)
                                )
                            },
                            onQuickAddApp = {
                                appPickerMode = AppPickerMode.ADD_APPS_TO_HOME
                                appPickerTargetId = null
                            },
                            onQuickAddFolder = {
                                appPickerMode = AppPickerMode.CREATE_NEW_FOLDER
                                appPickerTargetId = null
                            },
                            onQuickAddWidget = { showWidgetPicker = true }
                        )
                    }
                }

                HomePageIndicator(
                    pageCount = pageCount,
                    currentPage = pagerState.currentPage,
                    onSelectPage = { target ->
                        scope.launch { pagerState.animateScrollToPage(target) }
                    }
                )

                // Contextual Bottom Area: Resize HUD OR Edit Toolbar OR Modern Floating Dock
                AnimatedVisibility(
                    visible = selectedResizeItem != null,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut()
                ) {
                    selectedResizeItem?.let { resizingItem ->
                        HomeWidgetResizeHud(
                            item = resizingItem,
                            maxColumns = lastComputedColumns,
                            pageCount = (pageCount + 1).coerceAtMost(5),
                            onResize = { newCol, newRow ->
                                onSaveHomeItems(
                                    HomeWorkspaceMutations.resizeItem(
                                        currentItems = homeItems,
                                        itemId = resizingItem.id,
                                        newColSpan = newCol,
                                        newRowSpan = newRow,
                                        columns = lastComputedColumns
                                    )
                                )
                            },
                            onMoveOrder = { delta ->
                                onSaveHomeItems(
                                    HomeWorkspaceMutations.moveItemOrder(homeItems, resizingItem.id, delta)
                                )
                            },
                            onMoveToPage = { targetPage ->
                                onSaveHomeItems(
                                    HomeWorkspaceMutations.moveItemToPage(homeItems, resizingItem.id, targetPage)
                                )
                                scope.launch {
                                    if (targetPage < pageCount) {
                                        pagerState.animateScrollToPage(targetPage)
                                    }
                                }
                            },
                            onDelete = {
                                selectedResizeItemId = null
                                onSaveHomeItems(
                                    HomeWorkspaceMutations.removeItem(homeItems, resizingItem.id, appWidgetHostManager)
                                )
                            },
                            onDone = { selectedResizeItemId = null }
                        )
                    }
                }

                AnimatedVisibility(
                    visible = isEditMode && selectedResizeItem == null,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut()
                ) {
                    HomeEditActionBar(
                        onAddApps = {
                            appPickerMode = AppPickerMode.ADD_APPS_TO_HOME
                            appPickerTargetId = null
                        },
                        onAddFolder = {
                            appPickerMode = AppPickerMode.CREATE_NEW_FOLDER
                            appPickerTargetId = null
                        },
                        onAddWidget = { showWidgetPicker = true },
                        onOpenSettings = {
                            isEditMode = false
                            onOpenSettings()
                        }
                    )
                }

                AnimatedVisibility(
                    visible = !isEditMode && selectedResizeItem == null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    HomeDockBar(onOpenAppDrawer = onOpenAppDrawer)
                }
            }
        }

        // Modern Blurred Folder Overlay
        AnimatedVisibility(
            visible = openFolder != null,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.90f, animationSpec = tween(220)),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.92f, animationSpec = tween(160))
        ) {
            openFolder?.let { folder ->
                FolderOverlayDialog(
                    folderItem = folder,
                    appsByPackage = appsByPackage,
                    onDismiss = { openFolderId = null },
                    onLaunchApp = onLaunchApp,
                    onRenameFolder = { newTitle ->
                        onSaveHomeItems(HomeWorkspaceMutations.renameFolder(homeItems, folder.id, newTitle))
                    },
                    onAddAppsClick = {
                        appPickerMode = AppPickerMode.ADD_APPS_TO_FOLDER
                        appPickerTargetId = folder.id
                    },
                    onRemoveAppFromFolder = { pkg ->
                        onSaveHomeItems(HomeWorkspaceMutations.removeAppFromFolder(homeItems, folder.id, pkg))
                    },
                    onToggleFolderSize = {
                        onSaveHomeItems(HomeWorkspaceMutations.toggleFolderSize(homeItems, folder.id))
                    },
                    onDeleteFolder = {
                        openFolderId = null
                        onSaveHomeItems(HomeWorkspaceMutations.removeItem(homeItems, folder.id, appWidgetHostManager))
                    }
                )
            }
        }

        // Modern Blurred Favorites Overlay (matches Folder Overlay UX)
        AnimatedVisibility(
            visible = showFavoritesOverlay,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.90f, animationSpec = tween(220)),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.92f, animationSpec = tween(160))
        ) {
            FavoritesOverlayDialog(
                favoriteApps = favoriteApps,
                onDismiss = { showFavoritesOverlay = false },
                onLaunchApp = onLaunchApp,
                onAddFavoritesClick = {
                    appPickerMode = AppPickerMode.MANAGE_FAVORITES
                    appPickerTargetId = null
                },
                onRemoveFavorite = { pkg ->
                    if (favoritePackageNames.isNotEmpty()) {
                        onRemoveFavorite(pkg)
                    } else {
                        val remaining = favoriteApps
                            .map { it.packageName }
                            .filterNot { it == pkg }
                            .toSet()
                        onSetFavorites(remaining)
                    }
                }
            )
        }

        // Modern Blurred Performance Detail Overlay
        AnimatedVisibility(
            visible = showPerformanceDialog,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.90f, animationSpec = tween(220)),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.92f, animationSpec = tween(160))
        ) {
            PerformanceDetailDialog(
                onDismiss = { showPerformanceDialog = false }
            )
        }
    }

    // Long-press Item Action Menu
    actionDialogItem?.let { item ->
        val existingFolders = remember(homeItems) {
            homeItems.filter { it.type == HomeItemType.FOLDER }
        }
        HomeItemActionDialog(
            item = item,
            appInfo = if (item.type == HomeItemType.APP) appsByPackage[item.packageName] else null,
            existingFolders = existingFolders,
            pageCount = pageCount,
            onDismiss = { actionDialogItemId = null },
            onOpen = {
                when (item.type) {
                    HomeItemType.APP -> onLaunchApp(item.packageName)
                    HomeItemType.FOLDER -> openFolderId = item.id
                    HomeItemType.FAVORITES_WIDGET -> showFavoritesOverlay = true
                    HomeItemType.PERFORMANCE_WIDGET -> showPerformanceDialog = true
                    HomeItemType.LOCK_SCREEN_WIDGET -> showLockScheduleDialog = true
                    HomeItemType.APP_WIDGET,
                    HomeItemType.CLOCK_WIDGET -> selectedResizeItemId = item.id
                    HomeItemType.RECENTS_WIDGET -> Unit
                }
            },
            onResize = {
                when (item.type) {
                    HomeItemType.FOLDER -> {
                        onSaveHomeItems(HomeWorkspaceMutations.toggleFolderSize(homeItems, item.id))
                    }
                    HomeItemType.APP_WIDGET,
                    HomeItemType.CLOCK_WIDGET,
                    HomeItemType.FAVORITES_WIDGET,
                    HomeItemType.LOCK_SCREEN_WIDGET,
                    HomeItemType.PERFORMANCE_WIDGET -> {
                        selectedResizeItemId = item.id
                    }
                    HomeItemType.APP,
                    HomeItemType.RECENTS_WIDGET -> Unit
                }
            },
            onMoveToFolder = { targetFolderId ->
                onSaveHomeItems(HomeWorkspaceMutations.moveAppItemToFolder(homeItems, item.id, targetFolderId))
            },
            onCreateFolderWithApp = {
                appPickerMode = AppPickerMode.CREATE_FOLDER_FROM_APP
                appPickerTargetId = item.id
            },
            onAddAppsToFolder = {
                appPickerMode = AppPickerMode.ADD_APPS_TO_FOLDER
                appPickerTargetId = item.id
            },
            onMoveToPage = { targetPage ->
                onSaveHomeItems(HomeWorkspaceMutations.moveItemToPage(homeItems, item.id, targetPage))
            },
            onDelete = {
                if (selectedResizeItemId == item.id) selectedResizeItemId = null
                if (openFolderId == item.id) openFolderId = null
                onSaveHomeItems(HomeWorkspaceMutations.removeItem(homeItems, item.id, appWidgetHostManager))
            }
        )
    }

    // Searchable Multi-Select App Picker (Home Apps / New Folder / Folder Contents)
    appPickerMode?.let { mode ->
        val sourceItem = appPickerTargetId?.let { id -> homeItems.find { it.id == id } }
        val initialSelection = when (mode) {
            AppPickerMode.CREATE_FOLDER_FROM_APP -> sourceItem?.packageName?.let { setOf(it) } ?: emptySet()
            AppPickerMode.ADD_APPS_TO_FOLDER -> sourceItem?.folderPackages?.toSet() ?: emptySet()
            AppPickerMode.MANAGE_FAVORITES -> favoritePackageNames + pinnedFavoritePackages
            else -> emptySet()
        }
        val lockedSelection = if (mode == AppPickerMode.MANAGE_FAVORITES) {
            pinnedFavoritePackages
        } else {
            emptySet()
        }
        val dialogTitle = when (mode) {
            AppPickerMode.ADD_APPS_TO_HOME -> "Tambah Aplikasi ke Home"
            AppPickerMode.CREATE_NEW_FOLDER, AppPickerMode.CREATE_FOLDER_FROM_APP -> "Buat Folder Aplikasi"
            AppPickerMode.ADD_APPS_TO_FOLDER -> "Pilih Aplikasi Folder"
            AppPickerMode.MANAGE_FAVORITES -> "Pilih Aplikasi Favorit"
        }

        AppPickerDialog(
            title = dialogTitle,
            installedApps = installedApps,
            initialSelectedPackages = initialSelection,
            lockedPackages = lockedSelection,
            showFolderNameInput = mode == AppPickerMode.CREATE_NEW_FOLDER || mode == AppPickerMode.CREATE_FOLDER_FROM_APP,
            initialFolderName = if (mode == AppPickerMode.CREATE_FOLDER_FROM_APP) {
                appsByPackage[sourceItem?.packageName]?.label ?: "Folder"
            } else {
                "Folder Baru"
            },
            confirmLabel = when (mode) {
                AppPickerMode.ADD_APPS_TO_HOME -> "Tambahkan"
                AppPickerMode.CREATE_NEW_FOLDER, AppPickerMode.CREATE_FOLDER_FROM_APP -> "Buat Folder"
                AppPickerMode.ADD_APPS_TO_FOLDER, AppPickerMode.MANAGE_FAVORITES -> "Simpan"
            },
            onDismiss = {
                appPickerMode = null
                appPickerTargetId = null
            },
            onConfirm = { chosenFolderName, selectedPackages ->
                when (mode) {
                    AppPickerMode.ADD_APPS_TO_HOME -> {
                        onSaveHomeItems(
                            HomeWorkspaceMutations.addAppsToPage(
                                currentItems = homeItems,
                                packages = selectedPackages,
                                pageIndex = pagerState.currentPage
                            )
                        )
                    }
                    AppPickerMode.CREATE_NEW_FOLDER -> {
                        onSaveHomeItems(
                            HomeWorkspaceMutations.createFolder(
                                currentItems = homeItems,
                                title = chosenFolderName,
                                packages = selectedPackages,
                                pageIndex = pagerState.currentPage
                            )
                        )
                    }
                    AppPickerMode.CREATE_FOLDER_FROM_APP -> {
                        onSaveHomeItems(
                            HomeWorkspaceMutations.createFolder(
                                currentItems = homeItems,
                                title = chosenFolderName,
                                packages = selectedPackages,
                                pageIndex = sourceItem?.pageIndex ?: pagerState.currentPage,
                                removeSourceAppItemId = sourceItem?.id
                            )
                        )
                    }
                    AppPickerMode.ADD_APPS_TO_FOLDER -> {
                        val folderId = appPickerTargetId
                        if (folderId != null) {
                            val updated = homeItems.map { item ->
                                if (item.id == folderId && item.type == HomeItemType.FOLDER) {
                                    item.copy(folderPackages = selectedPackages.distinct())
                                } else {
                                    item
                                }
                            }
                            onSaveHomeItems(updated)
                        }
                    }
                    AppPickerMode.MANAGE_FAVORITES -> {
                        onSetFavorites(selectedPackages.toSet())
                    }
                }
                appPickerMode = null
                appPickerTargetId = null
            }
        )
    }

    // Android System & GABUT Widget Picker
    if (showWidgetPicker) {
        AppWidgetPickerDialog(
            appWidgetHostManager = appWidgetHostManager,
            appIconCache = appIconCache,
            maxColumns = lastComputedColumns,
            onDismiss = { showWidgetPicker = false },
            onSelectClockWidget = {
                showWidgetPicker = false
                onSaveHomeItems(
                    HomeWorkspaceMutations.addClockWidget(
                        currentItems = homeItems,
                        pageIndex = pagerState.currentPage
                    )
                )
            },
            onSelectFavoritesWidget = {
                showWidgetPicker = false
                onSaveHomeItems(
                    HomeWorkspaceMutations.addFavoritesWidget(
                        currentItems = homeItems,
                        pageIndex = pagerState.currentPage
                    )
                )
            },
            onSelectRecentsWidget = {
                showWidgetPicker = false
                onSaveHomeItems(
                    HomeWorkspaceMutations.addRecentsWidget(
                        currentItems = homeItems,
                        pageIndex = pagerState.currentPage
                    )
                )
            },
            onSelectPerformanceWidget = {
                showWidgetPicker = false
                onSaveHomeItems(
                    HomeWorkspaceMutations.addPerformanceWidget(
                        currentItems = homeItems,
                        pageIndex = pagerState.currentPage
                    )
                )
            },
            onSelectLockScreenWidget = {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
                    Toast.makeText(
                        context,
                        "Widget Kunci Layar memerlukan minimal Android 9",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    showWidgetPicker = false
                    onSaveHomeItems(
                        HomeWorkspaceMutations.addLockScreenWidget(
                            currentItems = homeItems,
                            pageIndex = pagerState.currentPage
                        )
                    )
                }
            },
            onSelectWidget = { option ->
                showWidgetPicker = false
                onRequestAddAppWidget(option, pagerState.currentPage)
            }
        )
    }

    // Modern Blurred Lock Screen Schedule Dialog
    if (showLockScheduleDialog) {
        LockScheduleDialog(
            scheduleState = lockScheduleState,
            isDeviceAdminActive = isDeviceAdminActive,
            onDismiss = { showLockScheduleDialog = false },
            onRequestDeviceAdmin = onRequestDeviceAdmin,
            onScheduleLock = { hour, minute ->
                showLockScheduleDialog = false
                onScheduleLock(hour, minute)
            },
            onCancelSchedule = onCancelLockSchedule,
            onLockNow = {
                showLockScheduleDialog = false
                onLockNow()
            }
        )
    }
}
