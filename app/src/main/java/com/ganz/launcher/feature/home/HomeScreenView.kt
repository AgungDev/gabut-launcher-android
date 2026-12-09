package com.ganz.launcher.feature.home

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.ganz.launcher.R
import com.ganz.launcher.core.design.theme.FuturisticBackground
import com.ganz.launcher.core.design.theme.GlassButton
import com.ganz.launcher.core.design.theme.GlassCard
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.PackageManagerHelper
import com.ganz.launcher.feature.weather.WeatherService
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreenView(
    installedApps: List<AppInfo>,
    favoritePackageNames: Set<String>,
    recentPackageNames: List<String>,
    onOpenAppDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onCleanMemory: () -> Unit,
    onLockScreenShortcut: () -> Unit,
    weatherService: WeatherService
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
    val dateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale("id", "ID"))

    val hourString = hourFormat.format(currentTime)
    val minuteString = minuteFormat.format(currentTime)
    val dateString = dateFormat.format(currentTime)

    val favoriteApps = remember(installedApps, favoritePackageNames) {
        val mapped = favoritePackageNames.mapNotNull { pkg ->
            installedApps.find { it.packageName == pkg }
        }
        if (mapped.isNotEmpty()) mapped.take(4) else installedApps.take(4)
    }

    val recentApps = remember(installedApps, recentPackageNames) {
        val mapped = recentPackageNames.mapNotNull { pkg ->
            installedApps.find { it.packageName == pkg }
        }
        if (mapped.isNotEmpty()) mapped else installedApps.take(6)
    }

    FuturisticBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_gbt_logo),
                        contentDescription = "GBT Logo",
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "G A B U T",
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Great Apps, Beautifully Unified Today.",
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                GlassButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(42.dp),
                    cornerRadius = 21.dp
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Clock & Weather Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Clock + Date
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
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = (-1).sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateString,
                        color = colors.textPrimary.copy(alpha = 0.9f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Weather Widget Card
                val weather = weatherService.state
                GlassCard(
                    modifier = Modifier
                        .width(140.dp)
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

            Spacer(modifier = Modifier.height(20.dp))

            // Search Bar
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
                    // Google colored logo placeholder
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

            Spacer(modifier = Modifier.height(18.dp))

            // Middle Section: Favorite Apps + Shortcuts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Favorite Apps Card (Weight 1.5)
                GlassCard(
                    modifier = Modifier
                        .weight(1.5f)
                        .fillMaxSize(),
                    cornerRadius = 22.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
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

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            favoriteApps.forEach { app ->
                                AppGridItemCompact(
                                    app = app,
                                    onClick = { onLaunchApp(app.packageName) }
                                )
                            }
                        }
                    }
                }

                // Shortcuts Card (Weight 1.0)
                GlassCard(
                    modifier = Modifier
                        .weight(1.0f)
                        .fillMaxSize(),
                    cornerRadius = 22.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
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

                        // Shortcut Row 1: Memory Clean
                        ShortcutRowItem(
                            icon = Icons.Default.RocketLaunch,
                            label = "Bersihkan Memori",
                            tint = colors.accentCyan,
                            onClick = onCleanMemory
                        )

                        // Shortcut Row 2: Lock Screen
                        ShortcutRowItem(
                            icon = Icons.Default.Lock,
                            label = "Kunci Layar",
                            tint = colors.primaryViolet,
                            onClick = onLockScreenShortcut
                        )

                        // Shortcut Row 3: Settings
                        ShortcutRowItem(
                            icon = Icons.Default.Settings,
                            label = "Pengaturan",
                            tint = colors.electricBlue,
                            onClick = onOpenSettings
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Recent Applications Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 10.dp)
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

            // Page Indicator (3 dots)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colors.textSecondary.copy(alpha = 0.4f))
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.primaryViolet)
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colors.textSecondary.copy(alpha = 0.4f))
                )
            }

            // Bottom Glass Dock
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
                    // 1. Phone
                    DockIconButton(
                        iconRes = null,
                        vectorIcon = Icons.Default.Navigation,
                        tint = Color(0xFF4CAF50),
                        onClick = { launchDefaultDialer(context) }
                    )

                    // 2. Messages
                    DockIconButton(
                        iconRes = null,
                        vectorIcon = Icons.Default.Mic,
                        tint = Color(0xFF2196F3),
                        onClick = { launchDefaultMessaging(context) }
                    )

                    // 3. App Drawer (Main Button)
                    DockIconButton(
                        iconRes = null,
                        vectorIcon = Icons.Default.GridView,
                        tint = colors.primaryViolet,
                        isPrimary = true,
                        onClick = onOpenAppDrawer
                    )

                    // 4. Camera
                    DockIconButton(
                        iconRes = null,
                        vectorIcon = Icons.Default.PhotoCamera,
                        tint = Color(0xFFFF9800),
                        onClick = { launchDefaultCamera(context) }
                    )

                    // 5. Settings
                    DockIconButton(
                        iconRes = null,
                        vectorIcon = Icons.Default.Settings,
                        tint = colors.textSecondary,
                        onClick = onOpenSettings
                    )
                }
            }
        }
    }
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
            if (app.icon != null) {
                val bitmap = remember(app.icon) {
                    app.icon.toBitmap().asImageBitmap()
                }
                Image(
                    bitmap = bitmap,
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
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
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
    iconRes: Int?,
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
                if (isPrimary) colors.primaryViolet.copy(alpha = 0.3f)
                else colors.glassPanel.copy(alpha = 0.5f)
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

private fun launchDefaultMessaging(context: Context) {
    try {
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            data = android.net.Uri.parse("sms:")
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        PackageManagerHelper.launchApp(context, "com.android.mms")
    }
}

private fun launchDefaultCamera(context: Context) {
    try {
        val intent = android.content.Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        PackageManagerHelper.launchApp(context, "com.android.camera")
    }
}
