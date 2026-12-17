package com.ganz.launcher.feature.home.dialogs

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ganz.launcher.core.design.theme.AppIconBox
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.core.design.theme.rememberClockState
import com.ganz.launcher.core.platform.AppIconCache
import com.ganz.launcher.core.platform.AppWidgetHostManager
import com.ganz.launcher.core.platform.InstalledAppWidgetGroup
import com.ganz.launcher.core.platform.InstalledWidgetOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun AppWidgetPickerDialog(
    appWidgetHostManager: AppWidgetHostManager,
    appIconCache: AppIconCache,
    maxColumns: Int,
    onDismiss: () -> Unit,
    onSelectClockWidget: () -> Unit,
    onSelectFavoritesWidget: () -> Unit,
    onSelectRecentsWidget: () -> Unit,
    onSelectLockScreenWidget: () -> Unit,
    onSelectPerformanceWidget: () -> Unit,
    onSelectWidget: (InstalledWidgetOption) -> Unit
) {
    val colors = LocalCustomColors.current
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var widgetGroups by remember { mutableStateOf<List<InstalledAppWidgetGroup>>(emptyList()) }
    var expandedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(maxColumns) {
        isLoading = true
        val loaded = withContext(Dispatchers.IO) {
            appWidgetHostManager.loadInstalledWidgetGroups(appIconCache, maxColumns)
        }
        widgetGroups = loaded
        if (loaded.size <= 3) {
            expandedPackages = loaded.map { it.packageName }.toSet()
        }
        isLoading = false
    }

    val filteredGroups = remember(widgetGroups, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) widgetGroups
        else widgetGroups.mapNotNull { group ->
            val appMatches = group.appLabel.lowercase(Locale.ROOT).contains(q)
            val matchingWidgets = if (appMatches) {
                group.widgets
            } else {
                group.widgets.filter { it.widgetLabel.lowercase(Locale.ROOT).contains(q) }
            }
            if (matchingWidgets.isEmpty()) null else group.copy(widgets = matchingWidgets)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ModernBlurPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 26.dp),
            cornerRadius = 28.dp,
            tintAlpha = 0.78f,
            highlightBorder = true,
            accentColor = colors.accentCyan
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Widget Aplikasi",
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pilih widget dari aplikasi terpasang (ukuran dapat diatur)",
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.glassPanel.copy(alpha = 0.65f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Search bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.secondaryBackground.copy(alpha = 0.7f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Cari widget atau nama aplikasi...",
                                color = colors.textSecondary,
                                fontSize = 13.sp
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            cursorBrush = SolidColor(colors.accentCyan),
                            textStyle = TextStyle(
                                color = colors.textPrimary,
                                fontSize = 13.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Hapus",
                            tint = colors.textSecondary,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }

                val clockMatchesSearch = remember(searchQuery) {
                    val q = searchQuery.trim().lowercase(Locale.ROOT)
                    q.isEmpty() || listOf("jam", "waktu", "tanggal", "clock", "time", "gabut").any { it.contains(q) || q.contains(it) }
                }
                val favoritesMatchesSearch = remember(searchQuery) {
                    val q = searchQuery.trim().lowercase(Locale.ROOT)
                    q.isEmpty() || listOf("favorit", "faforit", "favorite", "bintang", "aplikasi", "gabut").any { it.contains(q) || q.contains(it) }
                }
                val recentsMatchesSearch = remember(searchQuery) {
                    val q = searchQuery.trim().lowercase(Locale.ROOT)
                    q.isEmpty() || listOf("terbaru", "recent", "riwayat", "aplikasi", "gabut").any { it.contains(q) || q.contains(it) }
                }
                val lockMatchesSearch = remember(searchQuery) {
                    val q = searchQuery.trim().lowercase(Locale.ROOT)
                    q.isEmpty() || listOf("kunci", "lock", "layar", "timer", "countdown", "tidur", "sleep", "gabut").any { it.contains(q) || q.contains(it) }
                }
                val performanceMatchesSearch = remember(searchQuery) {
                    val q = searchQuery.trim().lowercase(Locale.ROOT)
                    q.isEmpty() || listOf("performa", "performance", "ram", "disk", "storage", "memori", "clean", "bersih", "gabut").any { it.contains(q) || q.contains(it) }
                }
                val hasMatchingGabutWidgets = clockMatchesSearch ||
                    favoritesMatchesSearch ||
                    recentsMatchesSearch ||
                    lockMatchesSearch ||
                    performanceMatchesSearch

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    color = colors.accentCyan,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Memuat widget aplikasi...",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    filteredGroups.isEmpty() && !hasMatchingGabutWidgets -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tidak ada widget aplikasi yang ditemukan.",
                                color = colors.textSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 200.dp, max = 440.dp),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (hasMatchingGabutWidgets) {
                                item(
                                    key = "gabut_builtin_widgets_section",
                                    contentType = "builtin_widgets"
                                ) {
                                    GabutBuiltInWidgetsSection(
                                        showClock = clockMatchesSearch,
                                        showFavorites = favoritesMatchesSearch,
                                        showRecents = recentsMatchesSearch,
                                        showLockScreen = lockMatchesSearch,
                                        showPerformance = performanceMatchesSearch,
                                        onSelectClock = onSelectClockWidget,
                                        onSelectFavorites = onSelectFavoritesWidget,
                                        onSelectRecents = onSelectRecentsWidget,
                                        onSelectLockScreen = onSelectLockScreenWidget,
                                        onSelectPerformance = onSelectPerformanceWidget
                                    )
                                }
                            }

                            items(
                                items = filteredGroups,
                                key = { it.packageName },
                                contentType = { "widget_app_group" }
                            ) { group ->
                                val isExpanded = searchQuery.isNotBlank() || expandedPackages.contains(group.packageName)

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(colors.secondaryBackground.copy(alpha = 0.58f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                expandedPackages = if (expandedPackages.contains(group.packageName)) {
                                                    expandedPackages - group.packageName
                                                } else {
                                                    expandedPackages + group.packageName
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AppIconBox(
                                            iconBitmap = group.appIcon,
                                            label = group.appLabel,
                                            modifier = Modifier.size(36.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = 4.dp,
                                            fallbackFontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = group.appLabel,
                                                color = colors.textPrimary,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${group.widgets.size} widget",
                                                color = colors.accentCyan,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    AnimatedVisibility(visible = isExpanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            group.widgets.forEach { option ->
                                                WidgetOptionRow(
                                                    option = option,
                                                    onClick = { onSelectWidget(option) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetOptionRow(
    option: InstalledWidgetOption,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.glassPanel.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 74.dp, height = 52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.mainBackground.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            if (option.previewBitmap != null) {
                Image(
                    bitmap = option.previewBitmap,
                    contentDescription = option.widgetLabel,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(width = 68.dp, height = 46.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Widgets,
                    contentDescription = null,
                    tint = colors.primaryViolet,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = option.widgetLabel,
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.primaryViolet.copy(alpha = 0.28f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${option.suggestedColSpan}×${option.suggestedRowSpan}",
                    color = colors.accentCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(colors.primaryViolet),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Tambah widget",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun GabutBuiltInWidgetsSection(
    showClock: Boolean,
    showFavorites: Boolean,
    showRecents: Boolean,
    showLockScreen: Boolean,
    showPerformance: Boolean,
    onSelectClock: () -> Unit,
    onSelectFavorites: () -> Unit,
    onSelectRecents: () -> Unit,
    onSelectLockScreen: () -> Unit,
    onSelectPerformance: () -> Unit
) {
    val colors = LocalCustomColors.current
    val clockState = rememberClockState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.secondaryBackground.copy(alpha = 0.65f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Widget GABUT",
            color = colors.accentCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        if (showClock) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.glassPanel.copy(alpha = 0.55f))
                    .clickable(onClick = onSelectClock)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val clockAnnotated = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = colors.textPrimary)) {
                            append(clockState.hourString)
                        }
                        withStyle(style = SpanStyle(color = colors.primaryViolet)) {
                            append(":${clockState.minuteString}")
                        }
                    }
                    Text(
                        text = clockAnnotated,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = clockState.dateString,
                        color = colors.textPrimary.copy(alpha = 0.88f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Jam & Tanggal",
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SizeBadgePill(text = "2×1")
                }

                Spacer(modifier = Modifier.width(10.dp))
                AddCircleBadge(contentDescription = "Tambah widget waktu")
            }
        }

        if (showFavorites) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.glassPanel.copy(alpha = 0.55f))
                    .clickable(onClick = onSelectFavorites)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.mainBackground.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = colors.accentCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aplikasi Favorit",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Bingkai kaca blur ala folder",
                        color = colors.textSecondary,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SizeBadgePill(text = "2×1")
                }

                Spacer(modifier = Modifier.width(10.dp))
                AddCircleBadge(contentDescription = "Tambah widget favorit")
            }
        }

        if (showRecents) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.glassPanel.copy(alpha = 0.55f))
                    .clickable(onClick = onSelectRecents)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.mainBackground.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = colors.electricBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aplikasi Terbaru",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Scroll horizontal tanpa bingkai",
                        color = colors.textSecondary,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SizeBadgePill(text = "4×1 Fixed")
                }

                Spacer(modifier = Modifier.width(10.dp))
                AddCircleBadge(contentDescription = "Tambah widget terbaru")
            }
        }

        if (showLockScreen) {
            val isSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.glassPanel.copy(alpha = if (isSupported) 0.55f else 0.30f))
                    .clickable(onClick = onSelectLockScreen)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.mainBackground.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LockClock,
                        contentDescription = null,
                        tint = if (isSupported) colors.primaryViolet else colors.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kunci Layar Otomatis",
                        color = if (isSupported) colors.textPrimary else colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isSupported) {
                            "Countdown mati layar sesuai jam pilihan"
                        } else {
                            "Tidak didukung — memerlukan minimal Android 9"
                        },
                        color = if (isSupported) colors.textSecondary else Color(0xFFFF8A80),
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SizeBadgePill(text = if (isSupported) "2×1" else "Min Android 9")
                }

                Spacer(modifier = Modifier.width(10.dp))
                AddCircleBadge(contentDescription = "Tambah widget kunci layar")
            }
        }

        if (showPerformance) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.glassPanel.copy(alpha = 0.55f))
                    .clickable(onClick = onSelectPerformance)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.mainBackground.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = colors.accentCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cek Performa",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Pantau RAM, Disk & bersihkan memori",
                        color = colors.textSecondary,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SizeBadgePill(text = "2×1")
                }

                Spacer(modifier = Modifier.width(10.dp))
                AddCircleBadge(contentDescription = "Tambah widget performa")
            }
        }
    }
}

@Composable
private fun SizeBadgePill(text: String) {
    val colors = LocalCustomColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.primaryViolet.copy(alpha = 0.28f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = colors.accentCyan,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AddCircleBadge(contentDescription: String) {
    val colors = LocalCustomColors.current
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(colors.primaryViolet),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}
