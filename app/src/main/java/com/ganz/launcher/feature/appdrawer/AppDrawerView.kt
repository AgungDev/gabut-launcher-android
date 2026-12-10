package com.ganz.launcher.feature.appdrawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ganz.launcher.core.design.theme.AppIconBox
import com.ganz.launcher.core.design.theme.CustomLauncherColors
import com.ganz.launcher.core.design.theme.GlassCard
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.PackageManagerHelper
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
            private var startedAtTop = false

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (isAtTop && available.y > 0f) {
                        if (!startedAtTop) {
                            startedAtTop = true
                            onInteractiveDragStart?.invoke()
                        }
                    } else if (available.y < 0f || !isAtTop) {
                        startedAtTop = false
                    }
                }

                if (startedAtTop && isAtTop && available.y > 0f) {
                    onInteractiveDrag?.invoke(available.y)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (startedAtTop && isAtTop && available.y > 0f) {
                    onInteractiveDrag?.invoke(available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (startedAtTop) {
                    startedAtTop = false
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
            // Header Bar & Categories Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                if (isAtTop) {
                                    onInteractiveDragStart?.invoke()
                                }
                            },
                            onVerticalDrag = { change, dragAmount ->
                                if (isAtTop && dragAmount > 0f) {
                                    if (onInteractiveDrag != null) {
                                        change.consume()
                                        onInteractiveDrag(dragAmount)
                                    }
                                }
                            },
                            onDragEnd = {
                                if (isAtTop) onInteractiveDragEnd?.invoke(0f)
                            },
                            onDragCancel = {
                                if (isAtTop) onInteractiveDragEnd?.invoke(0f)
                            }
                        )
                    }
            ) {
                Column {
                    // Top Search Bar with Settings Gear Button at Top-Right
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .padding(horizontal = 16.dp),
                        cornerRadius = 26.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = colors.textPrimary,
                                    fontSize = 14.sp
                                ),
                                cursorBrush = SolidColor(colors.primaryViolet),
                                decorationBox = { innerTextField ->
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Cari aplikasi...",
                                            color = colors.textSecondary,
                                            fontSize = 14.sp
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                            if (searchQuery.isNotEmpty()) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = colors.textSecondary,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { searchQuery = "" }
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice Search",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }

                            // Launcher Settings Button in Search Bar Top-Right
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Pengaturan Launcher",
                                tint = colors.primaryViolet,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clickable { onOpenSettings() }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Category Filter Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CategoryPill(
                            label = "Semua",
                            icon = Icons.Default.GridView,
                            isSelected = selectedCategory == AppCategory.SEMUA,
                            onClick = { selectedCategory = AppCategory.SEMUA }
                        )
                        CategoryPill(
                            label = "Favorit",
                            icon = Icons.Default.Star,
                            isSelected = selectedCategory == AppCategory.FAVORIT,
                            onClick = { selectedCategory = AppCategory.FAVORIT }
                        )
                        CategoryPill(
                            label = "Sistem",
                            icon = Icons.Default.Settings,
                            isSelected = selectedCategory == AppCategory.SISTEM,
                            onClick = { selectedCategory = AppCategory.SISTEM }
                        )
                        CategoryPill(
                            label = "Media",
                            icon = Icons.Default.PlayArrow,
                            isSelected = selectedCategory == AppCategory.MEDIA,
                            onClick = { selectedCategory = AppCategory.MEDIA }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // App Grid + Alphabet Index Side-by-Side
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // 4-Column App Grid with stable keys
                if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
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
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        state = gridState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = bottomPadding + 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = filteredApps,
                            key = { app -> app.packageName },
                            contentType = { "app_drawer_item" }
                        ) { app ->
                            val isFav = favoritePackageNames.contains(app.packageName)
                            AppDrawerGridItem(
                                app = app,
                                isFavorite = isFav,
                                colors = colors,
                                onLaunchApp = onLaunchApp,
                                onSelectAppForMenu = onSelectAppLambda
                            )
                        }
                    }
                }

                // Isolated Alphabet Index Bar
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

        // App Options Context Menu Frosted Glass Dialog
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
                        // Header with App Icon & Label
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

                        // Action 1: Open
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

                        // Action 2: Toggle Favorite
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

                        // Action 3: App Details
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

                        // Action 4: Uninstall App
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

                        // Close Action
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

@Composable
fun AlphabetIndexBar(
    alphabetList: List<String>,
    gridState: LazyGridState,
    filteredApps: List<AppInfo>,
    bottomPadding: Dp,
    colors: CustomLauncherColors = LocalCustomColors.current,
    onLetterSelected: (String) -> Unit
) {
    val visibleInitialLetters by remember(filteredApps) {
        derivedStateOf {
            val visibleInfos = gridState.layoutInfo.visibleItemsInfo
            if (visibleInfos.isEmpty()) return@derivedStateOf emptySet<String>()
            val set = mutableSetOf<String>()
            for (info in visibleInfos) {
                val index = info.index
                if (index in filteredApps.indices) {
                    set.add(filteredApps[index].initialLetter)
                }
            }
            set
        }
    }

    Column(
        modifier = Modifier
            .width(26.dp)
            .fillMaxHeight()
            .padding(bottom = bottomPadding + 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        alphabetList.forEach { char ->
            AlphabetLetterItem(
                char = char,
                isVisibleOnScreen = visibleInitialLetters.contains(char),
                colors = colors,
                onClick = onLetterSelected
            )
        }
    }
}

@Composable
fun AlphabetLetterItem(
    char: String,
    isVisibleOnScreen: Boolean,
    colors: CustomLauncherColors = LocalCustomColors.current,
    onClick: (String) -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(if (isVisibleOnScreen) 22.dp else 18.dp)
            .clip(CircleShape)
            .background(
                if (isVisibleOnScreen) colors.primaryViolet.copy(alpha = 0.35f)
                else Color.Transparent
            )
            .clickable { onClick(char) }
    ) {
        Text(
            text = char,
            color = if (isVisibleOnScreen) colors.primaryViolet else colors.textSecondary.copy(alpha = 0.45f),
            fontSize = if (isVisibleOnScreen) 12.sp else 10.sp,
            fontWeight = if (isVisibleOnScreen) FontWeight.ExtraBold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CategoryPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isSelected) colors.primaryViolet
                else colors.glassPanel.copy(alpha = 0.6f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else colors.textSecondary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (isSelected) Color.White else colors.textSecondary,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerGridItem(
    app: AppInfo,
    isFavorite: Boolean,
    colors: CustomLauncherColors = LocalCustomColors.current,
    onLaunchApp: (String) -> Unit,
    onSelectAppForMenu: (AppInfo) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onLaunchApp(app.packageName) },
                onLongClick = { onSelectAppForMenu(app) }
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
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
