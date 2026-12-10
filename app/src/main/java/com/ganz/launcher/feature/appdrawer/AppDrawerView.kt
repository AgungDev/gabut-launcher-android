package com.ganz.launcher.feature.appdrawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ganz.launcher.core.design.theme.AppIconBox
import com.ganz.launcher.core.design.theme.GlassCard
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.PackageManagerHelper
import com.ganz.launcher.feature.appdrawer.components.AlphabetIndexBar
import com.ganz.launcher.feature.appdrawer.components.AppDrawerCategoryTabs
import com.ganz.launcher.feature.appdrawer.components.AppDrawerGrid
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
    var selectedAppForMenu by remember { mutableStateOf<AppInfo?>(null) }

    val filteredApps = remember(installedApps, favoritePackageNames, searchQuery, selectedCategory) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        val isQueryBlank = query.isEmpty()

        installedApps.filter { app ->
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

    val onSelectAppLambda: (AppInfo) -> Unit = remember {
        { app -> selectedAppForMenu = app }
    }

    val isAtTop by remember {
        derivedStateOf {
            gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
        }
    }

    val nestedScrollConnection = remember(onBackToHome, onInteractiveDragStart, onInteractiveDrag, onInteractiveDragEnd) {
        object : NestedScrollConnection {
            private var isDraggingDrawer = false

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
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

    Box(
        modifier = Modifier
            .fillMaxSize()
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
                    .pointerInput(Unit) {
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

        selectedAppForMenu?.let { app ->
            val isFav = favoritePackageNames.contains(app.packageName)
            Dialog(
                onDismissRequest = { selectedAppForMenu = null }
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AppIconBox(
                                iconBitmap = app.iconBitmap,
                                label = app.label,
                                modifier = Modifier.size(38.dp),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = 4.dp,
                                fallbackFontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = app.label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.glassPanel.copy(alpha = 0.5f))
                                .clickable {
                                    selectedAppForMenu = null
                                    onLaunchApp(app.packageName)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Buka",
                                tint = colors.electricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Buka Aplikasi",
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.glassPanel.copy(alpha = 0.5f))
                                .clickable {
                                    selectedAppForMenu = null
                                    onToggleFavorite(app.packageName)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.StarBorder else Icons.Default.Star,
                                contentDescription = "Favorit",
                                tint = colors.primaryViolet,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (isFav) "Hapus dari Favorit" else "Tambah ke Favorit",
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.glassPanel.copy(alpha = 0.5f))
                                .clickable {
                                    selectedAppForMenu = null
                                    PackageManagerHelper.openAppDetails(context, app.packageName)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Detail",
                                tint = colors.accentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Detail Aplikasi",
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFF5252).copy(alpha = 0.2f))
                                .clickable {
                                    selectedAppForMenu = null
                                    PackageManagerHelper.uninstallApp(context, app.packageName)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Copot",
                                tint = Color(0xFFFF5252),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Copot Pemasangan",
                                color = Color(0xFFFF5252),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedAppForMenu = null }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tutup",
                                color = colors.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
