package com.ganz.launcher.feature.appdrawer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.backdropBlurCompat
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.PackageManagerHelper
import com.ganz.launcher.core.platform.PinnedFavorites
import com.ganz.launcher.feature.appdrawer.components.AlphabetIndexBar
import com.ganz.launcher.feature.appdrawer.components.AppDrawerCategoryTabs
import com.ganz.launcher.feature.appdrawer.components.AppDrawerContextMenuOverlay
import com.ganz.launcher.feature.appdrawer.components.AppDrawerGrid
import com.ganz.launcher.feature.appdrawer.components.AppDrawerMenuAnchor
import com.ganz.launcher.feature.appdrawer.components.AppDrawerSearchBar
import kotlinx.coroutines.launch
import java.util.Locale

enum class AppCategory {
    SEMUA, FAVORIT, SISTEM, MEDIA
}

@Composable
fun AppDrawerView(
    wallpaperUri: String = "",
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    installedApps: List<AppInfo>,
    favoritePackageNames: Set<String>,
    onLaunchApp: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToHome: ((String) -> Unit)? = null,
    onBackToHome: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onInteractiveDragStart: (() -> Unit)? = null,
    onInteractiveDrag: ((Float) -> Unit)? = null,
    onInteractiveDragEnd: ((Float) -> Unit)? = null
) {
    val context = LocalContext.current
    val colors = LocalCustomColors.current
    val scope = rememberCoroutineScope()
    val gridState = rememberLazyGridState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AppCategory.SEMUA) }
    var selectedMenuAnchor by remember { mutableStateOf<AppDrawerMenuAnchor?>(null) }

    var drawerRootOffset by remember { mutableStateOf(Offset.Zero) }
    var drawerContainerSize by remember { mutableStateOf(IntSize.Zero) }

    BackHandler(enabled = selectedMenuAnchor != null) {
        selectedMenuAnchor = null
    }

    LaunchedEffect(selectedCategory, searchQuery) {
        gridState.scrollToItem(0)
    }

    val filteredApps = remember(installedApps, favoritePackageNames, searchQuery, selectedCategory) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        val isQueryBlank = query.isEmpty()

        val filtered = installedApps.filter { app ->
            val matchesCategory = when (selectedCategory) {
                AppCategory.SEMUA -> true
                AppCategory.FAVORIT -> favoritePackageNames.contains(app.packageName)
                AppCategory.SISTEM -> app.isSystemApp
                AppCategory.MEDIA -> app.isMediaApp
            }
            if (!matchesCategory) return@filter false

            if (isQueryBlank) true else {
                app.label.lowercase(Locale.ROOT).contains(query) ||
                    app.packageName.lowercase(Locale.ROOT).contains(query)
            }
        }
        if (selectedCategory == AppCategory.FAVORIT) {
            filtered.sortedWith(
                compareBy<AppInfo> { if (PinnedFavorites.isPinnedPackage(it.packageName)) 0 else 1 }
                    .thenBy { it.label.lowercase(Locale.ROOT) }
            )
        } else {
            filtered
        }
    }

    val letterIndexMap = remember(filteredApps) {
        val map = mutableMapOf<String, Int>()
        map["#"] = 0
        filteredApps.forEachIndexed { index, app ->
            val letter = app.initialLetter
            if (!map.containsKey(letter)) {
                map[letter] = index
            }
        }
        map
    }

    val alphabetList = remember {
        listOf("#") + ('A'..'Z').map { it.toString() }
    }

    val onLetterClickLambda: (String) -> Unit = remember(letterIndexMap) {
        { char ->
            val targetIndex = letterIndexMap[char] ?: -1
            if (targetIndex >= 0) {
                scope.launch {
                    gridState.animateScrollToItem(targetIndex)
                }
            }
        }
    }

    val onSelectAppLambda: (AppDrawerMenuAnchor) -> Unit = remember {
        { anchor -> selectedMenuAnchor = anchor }
    }

    val isAtTop by remember {
        derivedStateOf {
            gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
        }
    }

    val isMenuOpen = selectedMenuAnchor != null

    val nestedScrollConnection = remember(
        onBackToHome,
        onInteractiveDragStart,
        onInteractiveDrag,
        onInteractiveDragEnd,
        isMenuOpen
    ) {
        object : NestedScrollConnection {
            private var isDraggingDrawer = false

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (isMenuOpen) return Offset.Zero
                if (source == NestedScrollSource.UserInput) {
                    if (isAtTop && available.y > 0f && !isDraggingDrawer) {
                        isDraggingDrawer = true
                        onInteractiveDragStart?.invoke()
                    }
                }

                if (isDraggingDrawer) {
                    if (available.y != 0f) {
                        onInteractiveDrag?.invoke(available.y)
                    }
                    if (available.y > 0f || isAtTop) {
                        return Offset(0f, available.y)
                    } else {
                        isDraggingDrawer = false
                    }
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (isDraggingDrawer) {
                    isDraggingDrawer = false
                    onInteractiveDragEnd?.invoke(available.y)
                    return available
                }
                return super.onPreFling(available)
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (isDraggingDrawer) {
                    isDraggingDrawer = false
                    onInteractiveDragEnd?.invoke(available.y)
                }
                return super.onPostFling(consumed, available)
            }
        }
    }

    val backdropBlurRadius by animateDpAsState(
        targetValue = if (isMenuOpen) 18.dp else 0.dp,
        animationSpec = tween(durationMillis = 220),
        label = "drawer_context_menu_blur"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                drawerRootOffset = coords.positionInWindow()
                drawerContainerSize = coords.size
            }
    ) {
        // Main App Drawer Content Layer (smoothly blurs when long-press menu opens)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .backdropBlurCompat(backdropBlurRadius)
                .background(colors.mainBackground.copy(alpha = 0.70f))
                .nestedScroll(nestedScrollConnection)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topPadding + 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(isMenuOpen) {
                            if (isMenuOpen) return@pointerInput
                            detectVerticalDragGestures(
                                onDragStart = {
                                    onInteractiveDragStart?.invoke()
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    onInteractiveDrag?.invoke(dragAmount)
                                },
                                onDragEnd = {
                                    onInteractiveDragEnd?.invoke(0f)
                                },
                                onDragCancel = {
                                    onInteractiveDragEnd?.invoke(0f)
                                }
                            )
                        }
                ) {
                    Column {
                        AppDrawerSearchBar(
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            onOpenSettings = onOpenSettings
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        AppDrawerCategoryTabs(
                            selectedCategory = selectedCategory,
                            onCategorySelected = { selectedCategory = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        AppDrawerGrid(
                            filteredApps = filteredApps,
                            favoritePackageNames = favoritePackageNames,
                            gridState = gridState,
                            bottomPadding = bottomPadding,
                            categoryKey = selectedCategory.name,
                            selectedPackageForMenu = selectedMenuAnchor?.app?.packageName,
                            colors = colors,
                            onLaunchApp = onLaunchApp,
                            onSelectAppForMenu = onSelectAppLambda
                        )
                    }

                    AlphabetIndexBar(
                        alphabetList = alphabetList,
                        gridState = gridState,
                        filteredApps = filteredApps,
                        bottomPadding = bottomPadding,
                        colors = colors,
                        onLetterSelected = onLetterClickLambda
                    )
                }
            }
        }

        // Anchored Blurred Context Menu Overlay (appears beside/below the selected app)
        AnimatedVisibility(
            visible = selectedMenuAnchor != null,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(140))
        ) {
            selectedMenuAnchor?.let { anchor ->
                val app = anchor.app
                val isPinnedFav = PinnedFavorites.isPinnedPackage(app.packageName)
                val isFav = isPinnedFav || favoritePackageNames.contains(app.packageName)

                AppDrawerContextMenuOverlay(
                    anchor = anchor,
                    drawerRootOffsetInWindow = drawerRootOffset,
                    drawerContainerSize = drawerContainerSize,
                    topPadding = topPadding,
                    bottomPadding = bottomPadding,
                    isFavorite = isFav,
                    isPinnedFavorite = isPinnedFav,
                    canUninstall = app.canUninstall,
                    onDismiss = { selectedMenuAnchor = null },
                    onLaunchApp = {
                        selectedMenuAnchor = null
                        onLaunchApp(app.packageName)
                    },
                    onAddToHome = onAddToHome?.let { addCallback ->
                        {
                            selectedMenuAnchor = null
                            addCallback(app.packageName)
                        }
                    },
                    onToggleFavorite = {
                        selectedMenuAnchor = null
                        onToggleFavorite(app.packageName)
                    },
                    onOpenDetails = {
                        selectedMenuAnchor = null
                        PackageManagerHelper.openAppDetails(context, app.packageName)
                    },
                    onUninstall = {
                        selectedMenuAnchor = null
                        PackageManagerHelper.uninstallApp(context, app.packageName)
                    }
                )
            }
        }
    }
}
