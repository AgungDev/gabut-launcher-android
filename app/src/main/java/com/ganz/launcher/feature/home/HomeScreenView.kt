package com.ganz.launcher.feature.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.R
import com.ganz.launcher.core.design.theme.GlassCard
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.rememberClockState
import com.ganz.launcher.core.design.widget.LauncherWidgetInfo
import com.ganz.launcher.core.design.widget.WidgetSize
import com.ganz.launcher.core.design.widget.WidgetType
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.data.repository.LauncherRepositoryImpl
import com.ganz.launcher.feature.home.components.EditableWidgetWrapper
import com.ganz.launcher.feature.home.components.HomeClockWidget
import com.ganz.launcher.feature.home.components.HomeDockBar
import com.ganz.launcher.feature.home.components.HomeFavoritesWidget
import com.ganz.launcher.feature.home.components.HomePerformanceWidget
import com.ganz.launcher.feature.home.components.HomeRecentsWidget
import com.ganz.launcher.feature.home.components.HomeSearchBarWidget
import com.ganz.launcher.feature.home.components.HomeShortcutsWidget
import com.ganz.launcher.feature.home.components.HomeWeatherWidget
import com.ganz.launcher.feature.home.dialogs.AddWidgetDialog
import com.ganz.launcher.feature.weather.WeatherService
import java.util.UUID

private enum class TouchGestureMode {
    IDLE,
    APP_DRAWER,
    NOTIFICATION_SHADE
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreenView(
    wallpaperUri: String = "",
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    installedApps: List<AppInfo>,
    favoritePackageNames: Set<String>,
    recentPackageNames: List<String>,
    widgetsList: List<LauncherWidgetInfo> = emptyList(),
    onSaveWidgets: (List<LauncherWidgetInfo>) -> Unit = {},
    onOpenAppDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onCleanMemory: () -> Unit,
    onLockScreenShortcut: () -> Unit,
    weatherService: WeatherService,
    getDrawerProgress: (() -> Float)? = null,
    onInteractiveDragStart: (() -> Unit)? = null,
    onInteractiveDrag: ((Float) -> Unit)? = null,
    onInteractiveDragEnd: ((Float) -> Unit)? = null,
    onExpandNotificationShade: (() -> Unit)? = null
) {
    val colors = LocalCustomColors.current

    val clockState = rememberClockState()
    val hourString = clockState.hourString
    val minuteString = clockState.minuteString
    val dateString = clockState.dateString

    val favoriteApps = remember(installedApps, favoritePackageNames) {
        val mapped = favoritePackageNames.mapNotNull { pkg ->
            installedApps.find { it.packageName == pkg }
        }
        if (mapped.isNotEmpty()) mapped else installedApps.take(4)
    }

    val recentApps = remember(installedApps, recentPackageNames) {
        val mapped = recentPackageNames.mapNotNull { pkg ->
            installedApps.find { it.packageName == pkg }
        }
        if (mapped.isNotEmpty()) mapped else installedApps.take(6)
    }

    var isEditMode by remember { mutableStateOf(false) }
    var showAddWidgetDialog by remember { mutableStateOf(false) }
    var currentWidgets by remember(widgetsList) {
        mutableStateOf(if (widgetsList.isNotEmpty()) widgetsList else listOf(
            LauncherWidgetInfo("w1", WidgetType.CLOCK_DATE, WidgetSize.MEDIUM, 1),
            LauncherWidgetInfo("w2", WidgetType.WEATHER, WidgetSize.SMALL, 1),
            LauncherWidgetInfo("w3", WidgetType.SEARCH_BAR, WidgetSize.FULL, 1),
            LauncherWidgetInfo("w4", WidgetType.FAVORITES, WidgetSize.MEDIUM, 1),
            LauncherWidgetInfo("w5", WidgetType.SHORTCUTS, WidgetSize.SMALL, 1),
            LauncherWidgetInfo("w6", WidgetType.RECENTS, WidgetSize.FULL, 1),
            LauncherWidgetInfo("w7", WidgetType.PERFORMANCE, WidgetSize.FULL, 0),
            LauncherWidgetInfo("w8", WidgetType.FAVORITES, WidgetSize.FULL, 2)
        ))
    }

    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })

    val homeNestedScrollConnection = remember(pagerState, getDrawerProgress, onOpenAppDrawer, onExpandNotificationShade, onInteractiveDragStart, onInteractiveDrag, onInteractiveDragEnd) {
        object : NestedScrollConnection {
            private var gestureMode = TouchGestureMode.IDLE
            private var accumulatedDownDrag = 0f

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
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

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .combinedClickable(
                onClick = {},
                onLongClick = { isEditMode = true }
            )
            .nestedScroll(homeNestedScrollConnection)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPadding + 8.dp, bottom = bottomPadding + 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_gbt_logo),
                    contentDescription = "GBT Logo",
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "G A B U T",
                        color = colors.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Great Apps, Beautifully Unified Today.",
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (isEditMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "✏️ Mode Edit Widget",
                        color = colors.accentCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showAddWidgetDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primaryViolet),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(34.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Widget", fontSize = 11.sp, color = Color.White)
                        }

                        Button(
                            onClick = {
                                isEditMode = false
                                onSaveWidgets(currentWidgets)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(34.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Selesai", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pageIndex ->
                val pageWidgets = remember(currentWidgets, pageIndex) {
                    currentWidgets.filter { it.pageIndex == pageIndex }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    if (pageWidgets.isEmpty()) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            cornerRadius = 22.dp
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Halaman ini belum memiliki widget\nKlik '+ Tambah Widget' untuk menambahkan",
                                    color = colors.textSecondary,
                                    fontSize = 13.sp,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }
                    } else {
                        var idx = 0
                        while (idx < pageWidgets.size) {
                            val current = pageWidgets[idx]
                            val next = pageWidgets.getOrNull(idx + 1)

                            if (current.size != WidgetSize.FULL && next != null && next.size != WidgetSize.FULL) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        EditableWidgetWrapper(
                                            widget = current,
                                            isEditMode = isEditMode,
                                            onDelete = {
                                                currentWidgets = currentWidgets.filter { it.id != current.id }
                                            },
                                            onResize = {
                                                val newSize = when (current.size) {
                                                    WidgetSize.SMALL -> WidgetSize.MEDIUM
                                                    WidgetSize.MEDIUM -> WidgetSize.FULL
                                                    WidgetSize.FULL -> WidgetSize.SMALL
                                                }
                                                currentWidgets = currentWidgets.map {
                                                    if (it.id == current.id) it.copy(size = newSize) else it
                                                }
                                            }
                                        ) {
                                            RenderSingleWidget(
                                                widget = current,
                                                hourString = hourString,
                                                minuteString = minuteString,
                                                dateString = dateString,
                                                weatherService = weatherService,
                                                favoriteApps = favoriteApps,
                                                recentApps = recentApps,
                                                onOpenAppDrawer = onOpenAppDrawer,
                                                onOpenSettings = onOpenSettings,
                                                onLaunchApp = onLaunchApp,
                                                onCleanMemory = onCleanMemory,
                                                onLockScreenShortcut = onLockScreenShortcut
                                            )
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f)) {
                                        EditableWidgetWrapper(
                                            widget = next,
                                            isEditMode = isEditMode,
                                            onDelete = {
                                                currentWidgets = currentWidgets.filter { it.id != next.id }
                                            },
                                            onResize = {
                                                val newSize = when (next.size) {
                                                    WidgetSize.SMALL -> WidgetSize.MEDIUM
                                                    WidgetSize.MEDIUM -> WidgetSize.FULL
                                                    WidgetSize.FULL -> WidgetSize.SMALL
                                                }
                                                currentWidgets = currentWidgets.map {
                                                    if (it.id == next.id) it.copy(size = newSize) else it
                                                }
                                            }
                                        ) {
                                            RenderSingleWidget(
                                                widget = next,
                                                hourString = hourString,
                                                minuteString = minuteString,
                                                dateString = dateString,
                                                weatherService = weatherService,
                                                favoriteApps = favoriteApps,
                                                recentApps = recentApps,
                                                onOpenAppDrawer = onOpenAppDrawer,
                                                onOpenSettings = onOpenSettings,
                                                onLaunchApp = onLaunchApp,
                                                onCleanMemory = onCleanMemory,
                                                onLockScreenShortcut = onLockScreenShortcut
                                            )
                                        }
                                    }
                                }
                                idx += 2
                            } else {
                                EditableWidgetWrapper(
                                    widget = current,
                                    isEditMode = isEditMode,
                                    onDelete = {
                                        currentWidgets = currentWidgets.filter { it.id != current.id }
                                    },
                                    onResize = {
                                        val newSize = when (current.size) {
                                            WidgetSize.SMALL -> WidgetSize.MEDIUM
                                            WidgetSize.MEDIUM -> WidgetSize.FULL
                                            WidgetSize.FULL -> WidgetSize.SMALL
                                        }
                                        currentWidgets = currentWidgets.map {
                                            if (it.id == current.id) it.copy(size = newSize) else it
                                        }
                                    }
                                ) {
                                    RenderSingleWidget(
                                        widget = current,
                                        hourString = hourString,
                                        minuteString = minuteString,
                                        dateString = dateString,
                                        weatherService = weatherService,
                                        favoriteApps = favoriteApps,
                                        recentApps = recentApps,
                                        onOpenAppDrawer = onOpenAppDrawer,
                                        onOpenSettings = onOpenSettings,
                                        onLaunchApp = onLaunchApp,
                                        onCleanMemory = onCleanMemory,
                                        onLockScreenShortcut = onLockScreenShortcut
                                    )
                                }
                                idx += 1
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                repeat(3) { index ->
                    val isActive = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(if (isActive) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (isActive) colors.primaryViolet
                                else colors.textSecondary.copy(alpha = 0.4f)
                            )
                    )
                }
            }

            HomeDockBar(onOpenAppDrawer = onOpenAppDrawer)
        }
    }

    if (showAddWidgetDialog) {
        AddWidgetDialog(
            currentPageIndex = pagerState.currentPage,
            onDismiss = { showAddWidgetDialog = false },
            onAddWidget = { newType, newSize, targetPage ->
                showAddWidgetDialog = false
                val newWidget = LauncherWidgetInfo(
                    id = UUID.randomUUID().toString(),
                    type = newType,
                    size = newSize,
                    pageIndex = targetPage
                )
                currentWidgets = currentWidgets + newWidget
                onSaveWidgets(currentWidgets)
            }
        )
    }
}

@Composable
fun RenderSingleWidget(
    widget: LauncherWidgetInfo,
    hourString: String,
    minuteString: String,
    dateString: String,
    weatherService: WeatherService,
    favoriteApps: List<AppInfo>,
    recentApps: List<AppInfo>,
    onOpenAppDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onCleanMemory: () -> Unit,
    onLockScreenShortcut: () -> Unit
) {
    when (widget.type) {
        WidgetType.CLOCK_DATE -> {
            HomeClockWidget(hourString = hourString, minuteString = minuteString, dateString = dateString)
        }
        WidgetType.WEATHER -> {
            HomeWeatherWidget(weatherService = weatherService)
        }
        WidgetType.SEARCH_BAR -> {
            HomeSearchBarWidget(onOpenAppDrawer = onOpenAppDrawer)
        }
        WidgetType.FAVORITES -> {
            HomeFavoritesWidget(favoriteApps = favoriteApps, onLaunchApp = onLaunchApp, onOpenAppDrawer = onOpenAppDrawer)
        }
        WidgetType.SHORTCUTS -> {
            HomeShortcutsWidget(onCleanMemory = onCleanMemory, onLockScreenShortcut = onLockScreenShortcut, onOpenSettings = onOpenSettings)
        }
        WidgetType.RECENTS -> {
            HomeRecentsWidget(recentApps = recentApps, onLaunchApp = onLaunchApp)
        }
        WidgetType.PERFORMANCE -> {
            HomePerformanceWidget(
                widgetSize = widget.size,
                dateString = dateString,
                hourString = hourString,
                minuteString = minuteString,
                weatherService = weatherService,
                onCleanMemory = onCleanMemory,
                onOpenSettings = onOpenSettings
            )
        }
    }
}
