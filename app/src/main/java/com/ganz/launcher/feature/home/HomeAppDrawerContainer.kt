package com.ganz.launcher.feature.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ganz.launcher.core.design.theme.FuturisticBackground
import com.ganz.launcher.core.design.widget.LauncherWidgetInfo
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.NotificationShadeHelper
import com.ganz.launcher.feature.appdrawer.AppDrawerView
import com.ganz.launcher.feature.weather.WeatherService
import kotlinx.coroutines.launch

@Composable
fun HomeAppDrawerContainer(
    wallpaperUri: String = "",
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    installedApps: List<AppInfo>,
    favoritePackageNames: Set<String>,
    recentPackageNames: List<String>,
    widgetsList: List<LauncherWidgetInfo> = emptyList(),
    onSaveWidgets: (List<LauncherWidgetInfo>) -> Unit = {},
    isAppDrawerRequested: Boolean,
    onOpenSettings: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCleanMemory: () -> Unit,
    onLockScreenShortcut: () -> Unit,
    weatherService: WeatherService,
    onAppDrawerStateChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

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

    var lastDragVelocity by remember { mutableFloatStateOf(0f) }

    fun animateToTarget(target: Float) {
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
        lastDragVelocity = deltaPx
        val currentProgress = drawerProgress.value
        val progressDelta = -deltaPx / screenHeightPx
        val newProgress = (currentProgress + progressDelta).coerceIn(0f, 1f)
        scope.launch {
            drawerProgress.snapTo(newProgress)
        }
    }

    fun handleDragEnd() {
        val current = drawerProgress.value
        if (current <= 0.05f && lastDragVelocity > 40f) {
            // Swiped down on Home Screen -> Open Android Notification Shade
            NotificationShadeHelper.expandNotificationShade(context)
            animateToTarget(0f)
        } else if (lastDragVelocity < -40f || (lastDragVelocity <= 0f && current > 0.22f)) {
            // Dragged upward -> Smoothly animate to App Drawer (1f)
            animateToTarget(1f)
        } else if (lastDragVelocity > 40f || (lastDragVelocity >= 0f && current < 0.78f)) {
            // Dragged downward -> Smoothly animate to Home Screen (0f)
            animateToTarget(0f)
        } else {
            animateToTarget(if (current > 0.5f) 1f else 0f)
        }
    }

    FuturisticBackground(wallpaperUri = wallpaperUri) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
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
            // Layer 1: Home Screen (Fades out smoothly to 0 alpha as App Drawer opens)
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
                    wallpaperUri = "",
                    topPadding = topPadding,
                    bottomPadding = bottomPadding,
                    installedApps = installedApps,
                    favoritePackageNames = favoritePackageNames,
                    recentPackageNames = recentPackageNames,
                    widgetsList = widgetsList,
                    onSaveWidgets = onSaveWidgets,
                    onOpenAppDrawer = { animateToTarget(1f) },
                    onOpenSettings = onOpenSettings,
                    onLaunchApp = onLaunchApp,
                    onCleanMemory = onCleanMemory,
                    onLockScreenShortcut = onLockScreenShortcut,
                    weatherService = weatherService,
                    onInteractiveDrag = { deltaPx -> handleDragDelta(deltaPx) },
                    onInteractiveDragEnd = { handleDragEnd() },
                    onExpandNotificationShade = {
                        NotificationShadeHelper.expandNotificationShade(context)
                    }
                )
            }

            // Layer 2: App Drawer (Slides up smoothly from bottom following gesture)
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
                    installedApps = installedApps,
                    favoritePackageNames = favoritePackageNames,
                    onLaunchApp = onLaunchApp,
                    onToggleFavorite = onToggleFavorite,
                    onBackToHome = { animateToTarget(0f) },
                    onInteractiveDrag = { deltaPx -> handleDragDelta(deltaPx) },
                    onInteractiveDragEnd = { handleDragEnd() }
                )
            }
        }
    }
}
