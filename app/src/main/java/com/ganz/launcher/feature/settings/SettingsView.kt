package com.ganz.launcher.feature.settings

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Palette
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.R
import com.ganz.launcher.core.design.theme.FuturisticBackground
import com.ganz.launcher.core.design.theme.GlassButton
import com.ganz.launcher.core.design.theme.GlassCard
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.data.LauncherThemeSettings
import com.ganz.launcher.feature.settings.components.ColorHexRow
import com.ganz.launcher.feature.settings.components.LauncherAdminSection
import com.ganz.launcher.feature.settings.components.ThemeSettingsSection
import com.ganz.launcher.feature.settings.components.WallpaperSection

@Composable
fun SettingsView(
    wallpaperUri: String = "",
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    themeSettings: LauncherThemeSettings,
    onUpdateAutoTheme: (Boolean) -> Unit,
    onUpdateColors: (String, String, String, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onExtractColorsFromWallpaper: (String) -> Unit,
    onSetWallpaperUri: (String) -> Unit,
    onRemoveWallpaper: () -> Unit,
    onResetDefaultTheme: () -> Unit = {},
    onBack: () -> Unit
) {
    val colors = LocalCustomColors.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val versionName = remember(context) {
        try {
            val packageInfo = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            packageInfo.versionName ?: "1.0.0"
        } catch (e: Exception) {
            "1.0.0"
        }
    }

    var mainBgHex by remember(themeSettings.mainBgHex) { mutableStateOf(themeSettings.mainBgHex) }
    var secBgHex by remember(themeSettings.secBgHex) { mutableStateOf(themeSettings.secBgHex) }
    var glassHex by remember(themeSettings.glassPanelHex) { mutableStateOf(themeSettings.glassPanelHex) }
    var violetHex by remember(themeSettings.violetHex) { mutableStateOf(themeSettings.violetHex) }
    var blueHex by remember(themeSettings.blueHex) { mutableStateOf(themeSettings.blueHex) }
    var cyanHex by remember(themeSettings.cyanHex) { mutableStateOf(themeSettings.cyanHex) }

    FuturisticBackground(wallpaperUri = wallpaperUri) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = topPadding + 12.dp, bottom = bottomPadding + 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassButton(
                    onClick = onBack,
                    modifier = Modifier.size(40.dp),
                    cornerRadius = 20.dp
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Pengaturan GABUT",
                    color = colors.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WallpaperSection(
                    themeSettings = themeSettings,
                    onSetWallpaperUri = onSetWallpaperUri,
                    onExtractColorsFromWallpaper = onExtractColorsFromWallpaper,
                    onRemoveWallpaper = onRemoveWallpaper
                )

                ThemeSettingsSection(
                    themeSettings = themeSettings,
                    onUpdateAutoTheme = onUpdateAutoTheme
                )

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Palette",
                                tint = colors.electricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Palet Warna UI",
                                color = colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        ColorHexRow(
                            label = "Background Utama",
                            hexValue = mainBgHex,
                            onValueChange = {
                                mainBgHex = it
                                if (it.length == 7 && it.startsWith("#")) {
                                    onUpdateColors(it, secBgHex, glassHex, violetHex, blueHex, cyanHex)
                                }
                            }
                        )
                        ColorHexRow(
                            label = "Background Sekunder",
                            hexValue = secBgHex,
                            onValueChange = {
                                secBgHex = it
                                if (it.length == 7 && it.startsWith("#")) {
                                    onUpdateColors(mainBgHex, it, glassHex, violetHex, blueHex, cyanHex)
                                }
                            }
                        )
                        ColorHexRow(
                            label = "Panel Glass",
                            hexValue = glassHex,
                            onValueChange = {
                                glassHex = it
                                if (it.length == 7 && it.startsWith("#")) {
                                    onUpdateColors(mainBgHex, secBgHex, it, violetHex, blueHex, cyanHex)
                                }
                            }
                        )
                        ColorHexRow(
                            label = "Primary Violet",
                            hexValue = violetHex,
                            onValueChange = {
                                violetHex = it
                                if (it.length == 7 && it.startsWith("#")) {
                                    onUpdateColors(mainBgHex, secBgHex, glassHex, it, blueHex, cyanHex)
                                }
                            }
                        )
                        ColorHexRow(
                            label = "Electric Blue",
                            hexValue = blueHex,
                            onValueChange = {
                                blueHex = it
                                if (it.length == 7 && it.startsWith("#")) {
                                    onUpdateColors(mainBgHex, secBgHex, glassHex, violetHex, it, cyanHex)
                                }
                            }
                        )
                        ColorHexRow(
                            label = "Accent Cyan",
                            hexValue = cyanHex,
                            onValueChange = {
                                cyanHex = it
                                if (it.length == 7 && it.startsWith("#")) {
                                    onUpdateColors(mainBgHex, secBgHex, glassHex, violetHex, blueHex, it)
                                }
                            }
                        )
                    }
                }

                LauncherAdminSection()

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_gbt_logo),
                            contentDescription = "GBT Logo",
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "G A B U T   L A U N C H E R",
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Versi $versionName",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Great Apps, Beautifully Unified Today.",
                            color = colors.primaryViolet,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
