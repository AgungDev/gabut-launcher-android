package com.ganz.launcher.feature.appdrawer.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.AppIconBox
import com.ganz.launcher.core.design.theme.CustomLauncherColors
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.platform.AppInfo

private class AppItemBoundsHolder {
    var itemBounds: Rect = Rect.Zero
    var iconBounds: Rect = Rect.Zero
}

@Composable
fun AppDrawerGrid(
    filteredApps: List<AppInfo>,
    favoritePackageNames: Set<String>,
    gridState: LazyGridState,
    bottomPadding: Dp,
    categoryKey: String = "",
    selectedPackageForMenu: String? = null,
    colors: CustomLauncherColors = LocalCustomColors.current,
    onLaunchApp: (String) -> Unit,
    onSelectAppForMenu: (AppDrawerMenuAnchor) -> Unit
) {
    if (filteredApps.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Tidak ada aplikasi ditemukan",
                color = colors.textSecondary,
                fontSize = 14.sp
            )
        }
    } else {
        // Hoist CompositionLocal lookup once outside the LazyVerticalGrid items scope
        val haptic = LocalHapticFeedback.current

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            state = gridState,
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 10.dp,
                top = 8.dp,
                bottom = bottomPadding + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = filteredApps,
                key = { app -> "$categoryKey:${app.packageName}" },
                contentType = { "app_drawer_item" }
            ) { app ->
                val isFav = favoritePackageNames.contains(app.packageName)
                AppDrawerGridItem(
                    app = app,
                    isFavorite = isFav,
                    isSelectedForMenu = selectedPackageForMenu == app.packageName,
                    colors = colors,
                    haptic = haptic,
                    onLaunchApp = onLaunchApp,
                    onSelectAppForMenu = onSelectAppForMenu
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerGridItem(
    app: AppInfo,
    isFavorite: Boolean,
    isSelectedForMenu: Boolean = false,
    colors: CustomLauncherColors = LocalCustomColors.current,
    haptic: HapticFeedback = LocalHapticFeedback.current,
    onLaunchApp: (String) -> Unit,
    onSelectAppForMenu: (AppDrawerMenuAnchor) -> Unit
) {
    // Plain non-observable holder avoids snapshot writes on every scroll layout pass
    val boundsHolder = remember(app.packageName) { AppItemBoundsHolder() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (isSelectedForMenu) 0.15f else 1f }
            .onGloballyPositioned { coords ->
                boundsHolder.itemBounds = coords.boundsInWindow()
            }
            .combinedClickable(
                onClick = { onLaunchApp(app.packageName) },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    val itemBounds = boundsHolder.itemBounds
                    val iconBounds = boundsHolder.iconBounds
                    onSelectAppForMenu(
                        AppDrawerMenuAnchor(
                            app = app,
                            itemBoundsInWindow = itemBounds,
                            iconBoundsInWindow = if (iconBounds != Rect.Zero) iconBounds else itemBounds
                        )
                    )
                }
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.onGloballyPositioned { coords ->
                boundsHolder.iconBounds = coords.boundsInWindow()
            }
        ) {
            AppIconBox(
                iconBitmap = app.iconBitmap,
                label = app.label,
                colors = colors,
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = 8.dp,
                fallbackFontSize = 20.sp
            )

            if (isFavorite) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(colors.primaryViolet)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = app.label,
            color = colors.textPrimary,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
