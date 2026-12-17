package com.ganz.launcher.feature.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ganz.launcher.core.design.theme.FuturisticBackground
import com.ganz.launcher.core.platform.AppIconCache
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.AppWidgetHostManager
import com.ganz.launcher.core.platform.InstalledWidgetOption
import com.ganz.launcher.core.platform.LockScheduleState
import com.ganz.launcher.core.platform.NotificationShadeHelper
import com.ganz.launcher.feature.appdrawer.AppDrawerView
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import kotlinx.coroutines.launch
import kotlin.math.abs

private class DrawerDragTracker {
    var lastDragTimestamp: Long = 0L
    var trackedVelocityY: Float = 0f
    var isDragging: Boolean = false
}

@Composable
fun HomeAppDrawerContainer(
    wallpaperUri: String = "",
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    installedApps: List<AppInfo>,
    favoritePackageNames: Set<String>,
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
    onAddAppToHomeFromDrawer: (String) -> Unit,
    isAppDrawerRequested: Boolean,
    onOpenSettings: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSetFavorites: (Set<String>) -> Unit = {},
    onRemoveFavorite: (String) -> Unit = {},
    onAppDrawerStateChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }

    // drawerProgress: 0f = Home Screen, 1f = App Drawer
    val drawerProgress = remember { Animatable(0f) }

    LaunchedEffect(isAppDrawerRequested) {
        val target = if (isAppDrawerRequested) 1f else 0f
        if (drawerProgress.targetValue != target) {
            drawerProgress.animateTo(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            onAppDrawerStateChanged(target > 0.5f)
        }
    }

    val dragTracker = remember { DrawerDragTracker() }

    fun resetVelocityTracking() {
        dragTracker.isDragging = true
        dragTracker.lastDragTimestamp = System.currentTimeMillis()
        dragTracker.trackedVelocityY = 0f
    }

    fun animateToTarget(target: Float) {
        if (target < 0.5f) {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
        }
        scope.launch {
            drawerProgress.animateTo(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            onAppDrawerStateChanged(target > 0.5f)
        }
    }

    fun handleDragDelta(deltaPx: Float) {
        dragTracker.isDragging = true
        val now = System.currentTimeMillis()
        if (dragTracker.lastDragTimestamp > 0L) {
            val dt = (now - dragTracker.lastDragTimestamp) / 1000f
            if (dt in 0.001f..0.2f) {
                val instantVelocity = deltaPx / dt
                dragTracker.trackedVelocityY = dragTracker.trackedVelocityY * 0.3f + instantVelocity * 0.7f
            } else if (dt > 0.2f) {
                dragTracker.trackedVelocityY = 0f
            }
        }
        dragTracker.lastDragTimestamp = now

        val currentProgress = drawerProgress.value
        val progressDelta = -deltaPx / screenHeightPx
        val newProgress = (currentProgress + progressDelta).coerceIn(0f, 1f)
        scope.launch {
            drawerProgress.snapTo(newProgress)
        }
    }

    LaunchedEffect(drawerProgress.isRunning) {
        if (!drawerProgress.isRunning && !dragTracker.isDragging) {
            val current = drawerProgress.value
            if (current in 0.005f..0.995f) {
                val target = if (current > 0.5f) 1f else 0f
                drawerProgress.animateTo(
                    targetValue = target,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                onAppDrawerStateChanged(target > 0.5f)
            }
        }
    }

    fun handleDragEnd(flingVelocityY: Float = 0f) {
        val now = System.currentTimeMillis()
        val dt = if (dragTracker.lastDragTimestamp > 0L) (now - dragTracker.lastDragTimestamp) / 1000f else 1f

        val effectiveVelocity = when {
            abs(flingVelocityY) > 100f -> flingVelocityY
            dt > 0.15f -> 0f
            else -> dragTracker.trackedVelocityY
        }

        val current = drawerProgress.value
        val target = when {
            effectiveVelocity < -350f -> 1f
            effectiveVelocity > 350f -> 0f
            else -> if (current > 0.5f) 1f else 0f
        }

        dragTracker.isDragging = false
        dragTracker.lastDragTimestamp = now
        dragTracker.trackedVelocityY = 0f
        animateToTarget(target)
    }

    FuturisticBackground(wallpaperUri = wallpaperUri) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = {
                            resetVelocityTracking()
                        },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            handleDragDelta(dragAmount)
                        },
                        onDragEnd = {
                            handleDragEnd()
                        },
                        onDragCancel = {
                            handleDragEnd()
                        }
                    )
                }
        ) {
            // Layer 1: Home Screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val progress = drawerProgress.value
                        alpha = (1f - progress * 2.2f).coerceIn(0f, 1f)
                        scaleX = 1f - 0.08f * progress
                        scaleY = 1f - 0.08f * progress
                        translationY = -screenHeightPx * 0.15f * progress
                    }
            ) {
                HomeScreenView(
                    topPadding = topPadding,
                    bottomPadding = bottomPadding,
                    installedApps = installedApps,
                    favoritePackageNames = favoritePackageNames,
                    recentPackageNames = recentPackageNames,
                    homeItems = homeItems,
                    lockScheduleState = lockScheduleState,
                    isDeviceAdminActive = isDeviceAdminActive,
                    appWidgetHostManager = appWidgetHostManager,
                    appIconCache = appIconCache,
                    onSaveHomeItems = onSaveHomeItems,
                    onRequestAddAppWidget = onRequestAddAppWidget,
                    onRequestDeviceAdmin = onRequestDeviceAdmin,
                    onScheduleLock = onScheduleLock,
                    onCancelLockSchedule = onCancelLockSchedule,
                    onLockNow = onLockNow,
                    onLockCountdownExpired = onLockCountdownExpired,
                    onOpenAppDrawer = { animateToTarget(1f) },
                    onOpenSettings = onOpenSettings,
                    onLaunchApp = onLaunchApp,
                    onSetFavorites = onSetFavorites,
                    onRemoveFavorite = onRemoveFavorite,
                    getDrawerProgress = { drawerProgress.value },
                    onInteractiveDragStart = { resetVelocityTracking() },
                    onInteractiveDrag = { deltaPx -> handleDragDelta(deltaPx) },
                    onInteractiveDragEnd = { velocityY -> handleDragEnd(velocityY) },
                    onExpandNotificationShade = {
                        NotificationShadeHelper.expandNotificationShade(context)
                    }
                )
            }

            val isDrawerVisible by remember(isAppDrawerRequested) {
                derivedStateOf { isAppDrawerRequested || drawerProgress.targetValue > 0.5f }
            }

            // Layer 2: App Drawer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val progress = drawerProgress.value
                        translationY = screenHeightPx * (1f - progress)
                        alpha = if (progress > 0.01f) 1f else 0f
                    }
            ) {
                AppDrawerView(
                    wallpaperUri = "",
                    topPadding = topPadding,
                    bottomPadding = bottomPadding,
                    isDrawerVisible = isDrawerVisible,
                    installedApps = installedApps,
                    favoritePackageNames = favoritePackageNames,
                    onLaunchApp = onLaunchApp,
                    onToggleFavorite = onToggleFavorite,
                    onAddToHome = { pkg ->
                        onAddAppToHomeFromDrawer(pkg)
                        animateToTarget(0f)
                    },
                    onBackToHome = { animateToTarget(0f) },
                    onOpenSettings = onOpenSettings,
                    onInteractiveDragStart = { resetVelocityTracking() },
                    onInteractiveDrag = { deltaPx -> handleDragDelta(deltaPx) },
                    onInteractiveDragEnd = { velocityY -> handleDragEnd(velocityY) }
                )
            }
        }
    }
}
