package com.ganz.launcher.feature.home

import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.ganz.launcher.R
import com.ganz.launcher.core.design.theme.FuturisticBackground
import com.ganz.launcher.core.design.theme.GlassButton
import com.ganz.launcher.core.design.theme.GlassCard
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.widget.LauncherWidgetInfo
import com.ganz.launcher.core.design.widget.WidgetSize
import com.ganz.launcher.core.design.widget.WidgetType
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.PackageManagerHelper
import com.ganz.launcher.data.LauncherPreferencesRepository
import com.ganz.launcher.feature.weather.WeatherService
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
    onInteractiveDrag: ((Float) -> Unit)? = null,
    onInteractiveDragEnd: (() -> Unit)? = null,
    onExpandNotificationShade: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val colors = LocalCustomColors.current

    var currentTime by remember { mutableStateOf(Date()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Date()
            delay(1000L)
        }
    }

    val hourFormat = SimpleDateFormat("HH", Locale.ROOT)
    val minuteFormat = SimpleDateFormat("mm", Locale.ROOT)
    val dateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())

    val hourString = hourFormat.format(currentTime)
    val minuteString = minuteFormat.format(currentTime)
    val dateString = dateFormat.format(currentTime)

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

    // Interactive Widget Customization State
    var isEditMode by remember { mutableStateOf(false) }
    var showAddWidgetDialog by remember { mutableStateOf(false) }
    var currentWidgets by remember(widgetsList) {
        mutableStateOf(if (widgetsList.isNotEmpty()) widgetsList else LauncherPreferencesRepository.defaultWidgets)
    }

    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })

    // NestedScrollConnection with strict touch session gesture exclusivity between App Drawer & Notification Shade
    val homeNestedScrollConnection = remember(pagerState, getDrawerProgress, onOpenAppDrawer, onExpandNotificationShade, onInteractiveDrag, onInteractiveDragEnd) {
        object : NestedScrollConnection {
            private var gestureMode = TouchGestureMode.IDLE
            private var accumulatedDownDrag = 0f

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    val absX = kotlin.math.abs(available.x)
                    val absY = kotlin.math.abs(available.y)

                    if (pagerState.isScrollInProgress || absX > 2f || absX >= absY) {
                        gestureMode = TouchGestureMode.IDLE
                        accumulatedDownDrag = 0f
                    } else {
                        // Lock gesture mode on initial touch movement in this touch session
                        if (gestureMode == TouchGestureMode.IDLE) {
                            if (available.y < -5f && absY > absX * 2.5f) {
                                gestureMode = TouchGestureMode.APP_DRAWER
                            } else if (available.y > 5f && absY > absX * 2.5f) {
                                val isAppDrawerActive = (getDrawerProgress?.invoke() ?: 0f) > 0.01f
                                gestureMode = if (isAppDrawerActive) TouchGestureMode.APP_DRAWER else TouchGestureMode.NOTIFICATION_SHADE
                            }
                        }

                        // Execute locked gesture mode exclusively for the remainder of this touch session
                        when (gestureMode) {
                            TouchGestureMode.APP_DRAWER -> {
                                accumulatedDownDrag = 0f
                                onInteractiveDrag?.invoke(available.y)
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
                if (source == NestedScrollSource.UserInput) {
                    val absX = kotlin.math.abs(available.x)
                    val absY = kotlin.math.abs(available.y)

                    if (pagerState.isScrollInProgress || absX > 2f || absX >= absY) {
                        gestureMode = TouchGestureMode.IDLE
                        accumulatedDownDrag = 0f
                    } else {
                        if (gestureMode == TouchGestureMode.IDLE) {
                            if (available.y < -5f && absY > absX * 2.5f) {
                                gestureMode = TouchGestureMode.APP_DRAWER
                            } else if (available.y > 5f && absY > absX * 2.5f) {
                                val isAppDrawerActive = (getDrawerProgress?.invoke() ?: 0f) > 0.01f
                                gestureMode = if (isAppDrawerActive) TouchGestureMode.APP_DRAWER else TouchGestureMode.NOTIFICATION_SHADE
                            }
                        }

                        when (gestureMode) {
                            TouchGestureMode.APP_DRAWER -> {
                                accumulatedDownDrag = 0f
                                onInteractiveDrag?.invoke(available.y)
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

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                val wasAppDrawer = (gestureMode == TouchGestureMode.APP_DRAWER)
                gestureMode = TouchGestureMode.IDLE
                accumulatedDownDrag = 0f
                if (wasAppDrawer) {
                    onInteractiveDragEnd?.invoke()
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
            // Persistent Header Bar (Perfectly Symmetrical Brand & Description)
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

            // Edit Mode Top Banner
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

            // 3 Horizontal Pages (Pages render widgets assigned to each pageIndex!)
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
                        // Render Page Widgets Dynamically based on WidgetType & Size!
                        var idx = 0
                        while (idx < pageWidgets.size) {
                            val current = pageWidgets[idx]
                            val next = pageWidgets.getOrNull(idx + 1)

                            // If two adjacent widgets are SMALL/MEDIUM, place them side-by-side in a Row!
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
                                // Full width or single widget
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

            // Page Indicator Dots (3 dots)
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

            // Bottom Glass Dock (Telephone, Contact, All Apps, Photo, Music)
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp),
                    cornerRadius = 34.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Telepone
                        DockIconButton(
                            vectorIcon = Icons.Default.Phone,
                            tint = Color(0xFF4CAF50),
                            onClick = { launchDefaultDialer(context) }
                        )

                        // 2. Contak
                        DockIconButton(
                            vectorIcon = Icons.Default.Contacts,
                            tint = Color(0xFF00BCD4),
                            onClick = { launchDefaultContacts(context) }
                        )

                        // 3. All App
                        DockIconButton(
                            vectorIcon = Icons.Default.GridView,
                            tint = colors.primaryViolet,
                            isPrimary = true,
                            onClick = onOpenAppDrawer
                        )

                        // 4. Foto
                        DockIconButton(
                            vectorIcon = Icons.Default.PhotoLibrary,
                            tint = Color(0xFFFF9800),
                            onClick = { launchDefaultGallery(context) }
                        )

                        // 5. Musik
                        DockIconButton(
                            vectorIcon = Icons.Default.MusicNote,
                            tint = Color(0xFFE91E63),
                            onClick = { launchDefaultMusic(context) }
                        )
                    }
                }
            }
        }
    }

    // Add Widget Picker Dialog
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EditableWidgetWrapper(
    widget: LauncherWidgetInfo,
    isEditMode: Boolean,
    onDelete: () -> Unit,
    onResize: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = LocalCustomColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onLongClick = {}
            )
    ) {
        content()

        // Edit Overlay Controls (Delete & Resize Buttons)
        if (isEditMode) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Resize Button
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(colors.electricBlue)
                        .clickable(onClick = onResize),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AspectRatio,
                        contentDescription = "Resize",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Delete Button
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF5252))
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Delete",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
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
            WidgetClockDate(hourString = hourString, minuteString = minuteString, dateString = dateString)
        }
        WidgetType.WEATHER -> {
            WidgetWeather(weatherService = weatherService)
        }
        WidgetType.SEARCH_BAR -> {
            WidgetSearchBar(onOpenAppDrawer = onOpenAppDrawer)
        }
        WidgetType.FAVORITES -> {
            WidgetFavorites(favoriteApps = favoriteApps, onLaunchApp = onLaunchApp, onOpenAppDrawer = onOpenAppDrawer)
        }
        WidgetType.SHORTCUTS -> {
            WidgetShortcuts(onCleanMemory = onCleanMemory, onLockScreenShortcut = onLockScreenShortcut, onOpenSettings = onOpenSettings)
        }
        WidgetType.RECENTS -> {
            WidgetRecents(recentApps = recentApps, onLaunchApp = onLaunchApp)
        }
        WidgetType.PERFORMANCE -> {
            WidgetPerformance(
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

@Composable
fun WidgetClockDate(hourString: String, minuteString: String, dateString: String) {
    val colors = LocalCustomColors.current
    Column {
        val clockAnnotated = buildAnnotatedString {
            withStyle(style = SpanStyle(color = colors.textPrimary)) {
                append(hourString)
            }
            withStyle(style = SpanStyle(color = colors.primaryViolet)) {
                append(":$minuteString")
            }
        }
        Text(
            text = clockAnnotated,
            fontSize = 48.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = (-1).sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = dateString,
            color = colors.textPrimary.copy(alpha = 0.9f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun WidgetWeather(weatherService: WeatherService) {
    val colors = LocalCustomColors.current
    val weather = weatherService.state
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.WbSunny,
                    contentDescription = "Weather",
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = weather.temperature,
                    color = colors.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Column {
                Text(
                    text = weather.condition,
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = "Location",
                        tint = colors.accentCyan,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = weather.location,
                        color = colors.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun WidgetSearchBar(onOpenAppDrawer: () -> Unit) {
    val colors = LocalCustomColors.current
    GlassButton(
        onClick = onOpenAppDrawer,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        cornerRadius = 26.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "G",
                color = colors.electricBlue,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Cari aplikasi, web...",
                color = colors.textSecondary,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Voice Search",
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Lens Search",
                tint = colors.accentCyan,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun WidgetFavorites(
    favoriteApps: List<AppInfo>,
    onLaunchApp: (String) -> Unit,
    onOpenAppDrawer: () -> Unit
) {
    val colors = LocalCustomColors.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        cornerRadius = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAppDrawer() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = "Favorites",
                        tint = colors.primaryViolet,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Aplikasi Favorit",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "More",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                favoriteApps.take(4).forEach { app ->
                    AppGridItemCompact(
                        app = app,
                        onClick = { onLaunchApp(app.packageName) }
                    )
                }
            }
        }
    }
}

@Composable
fun WidgetShortcuts(
    onCleanMemory: () -> Unit,
    onLockScreenShortcut: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalCustomColors.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        cornerRadius = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Shortcut",
                    tint = colors.electricBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Shortcut",
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            ShortcutRowItem(
                icon = Icons.Default.RocketLaunch,
                label = "Bersihkan Memori",
                tint = colors.accentCyan,
                onClick = onCleanMemory
            )

            ShortcutRowItem(
                icon = Icons.Default.Lock,
                label = "Kunci Layar",
                tint = colors.primaryViolet,
                onClick = onLockScreenShortcut
            )

            ShortcutRowItem(
                icon = Icons.Default.Settings,
                label = "Pengaturan",
                tint = colors.electricBlue,
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
fun WidgetRecents(
    recentApps: List<AppInfo>,
    onLaunchApp: (String) -> Unit
) {
    val colors = LocalCustomColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = "Recent",
                tint = colors.textSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Aplikasi Terbaru",
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(recentApps) { app ->
                AppGridItemCompact(
                    app = app,
                    onClick = { onLaunchApp(app.packageName) }
                )
            }
        }
    }
}

@Composable
fun WidgetPerformance(
    widgetSize: WidgetSize,
    dateString: String,
    hourString: String,
    minuteString: String,
    weatherService: WeatherService,
    onCleanMemory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalCustomColors.current
    val weather = weatherService.state

    val cardHeight = when (widgetSize) {
        WidgetSize.SMALL -> 150.dp
        WidgetSize.MEDIUM -> 160.dp
        WidgetSize.FULL -> 175.dp
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight),
        cornerRadius = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.RocketLaunch,
                        contentDescription = "Performance",
                        tint = colors.accentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ringkasan & Performa",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "$hourString:$minuteString • $dateString",
                    color = colors.primaryViolet,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.WbSunny,
                    contentDescription = "Weather",
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${weather.location}: ${weather.temperature}, ${weather.condition}",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.primaryViolet.copy(alpha = 0.35f))
                        .clickable(onClick = onCleanMemory),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.RocketLaunch,
                            contentDescription = "Clean Memory",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Bersihkan",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.glassPanel.copy(alpha = 0.6f))
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pengaturan",
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddWidgetDialog(
    currentPageIndex: Int,
    onDismiss: () -> Unit,
    onAddWidget: (WidgetType, WidgetSize, Int) -> Unit
) {
    val colors = LocalCustomColors.current
    var selectedType by remember { mutableStateOf(WidgetType.CLOCK_DATE) }
    var selectedSize by remember { mutableStateOf(WidgetSize.MEDIUM) }
    var targetPage by remember { mutableStateOf(currentPageIndex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.secondaryBackground,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = {
            Text(text = "Tambah Widget Ke Home", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(text = "Pilih Jenis Widget:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.accentCyan)
                WidgetType.values().forEach { type ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selectedType == type) colors.primaryViolet.copy(alpha = 0.3f)
                                else colors.glassPanel.copy(alpha = 0.4f)
                            )
                            .clickable { selectedType = type }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = type.title,
                            color = if (selectedType == type) colors.primaryViolet else colors.textPrimary,
                            fontWeight = if (selectedType == type) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Ukuran Widget:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.accentCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WidgetSize.values().forEach { size ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selectedSize == size) colors.electricBlue
                                    else colors.glassPanel
                                )
                                .clickable { selectedSize = size },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = size.label, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Halaman Target:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.accentCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Kiri (0)", 1 to "Utama (1)", 2 to "Kanan (2)").forEach { (pIndex, pLabel) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (targetPage == pIndex) colors.primaryViolet
                                    else colors.glassPanel
                                )
                                .clickable { targetPage = pIndex },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = pLabel, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAddWidget(selectedType, selectedSize, targetPage) },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryViolet)
            ) {
                Text(text = "Tambah", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Batal", color = colors.textSecondary)
            }
        }
    )
}

@Composable
fun AppGridItemCompact(
    app: AppInfo,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(58.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.secondaryBackground.copy(alpha = 0.8f))
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (app.iconBitmap != null) {
                Image(
                    bitmap = app.iconBitmap,
                    contentDescription = app.label,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = app.label.take(1),
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = app.label,
            color = colors.textPrimary,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ShortcutRowItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DockIconButton(
    vectorIcon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Box(
        modifier = Modifier
            .size(if (isPrimary) 52.dp else 44.dp)
            .clip(CircleShape)
            .background(
                if (isPrimary) colors.primaryViolet.copy(alpha = 0.35f)
                else colors.glassPanel.copy(alpha = 0.55f)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = vectorIcon,
            contentDescription = "Dock Item",
            tint = tint,
            modifier = Modifier.size(if (isPrimary) 28.dp else 22.dp)
        )
    }
}

private fun launchDefaultDialer(context: Context) {
    try {
        val intent = android.content.Intent(android.content.Intent.ACTION_DIAL)
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (e: Exception) {
        PackageManagerHelper.launchApp(context, "com.android.dialer")
    }
}

private fun launchDefaultContacts(context: Context) {
    try {
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            data = android.net.Uri.parse("content://contacts/people")
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                addCategory(android.content.Intent.CATEGORY_APP_CONTACTS)
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e2: Exception) {
            PackageManagerHelper.launchApp(context, "com.android.contacts")
        }
    }
}

private fun launchDefaultGallery(context: Context) {
    try {
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            type = "image/*"
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                addCategory(android.content.Intent.CATEGORY_APP_GALLERY)
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e2: Exception) {
            PackageManagerHelper.launchApp(context, "com.google.android.apps.photos")
        }
    }
}

private fun launchDefaultMusic(context: Context) {
    try {
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            type = "audio/*"
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        try {
            val intent = android.content.Intent(android.provider.MediaStore.INTENT_ACTION_MUSIC_PLAYER).apply {
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e2: Exception) {
            PackageManagerHelper.launchApp(context, "com.google.android.music")
        }
    }
}
