package com.ganz.launcher.feature.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Palette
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
import androidx.compose.ui.graphics.Color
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
    onUpdateColors: (String, String, String, String, String, String) -> Unit,
    onExtractColorsFromWallpaper: (String) -> Unit,
    onSetWallpaperUri: (String) -> Unit,
    onRemoveWallpaper: () -> Unit,
    onResetDefaultTheme: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalCustomColors.current
    val scrollState = rememberScrollState()

    var mainBgHex by remember(themeSettings) { mutableStateOf(themeSettings.mainBgHex) }
    var secBgHex by remember(themeSettings) { mutableStateOf(themeSettings.secBgHex) }
    var glassHex by remember(themeSettings) { mutableStateOf(themeSettings.glassPanelHex) }
    var violetHex by remember(themeSettings) { mutableStateOf(themeSettings.violetHex) }
    var blueHex by remember(themeSettings) { mutableStateOf(themeSettings.blueHex) }
    var cyanHex by remember(themeSettings) { mutableStateOf(themeSettings.cyanHex) }

    val wallpaperLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val uriStr = it.toString()
            onSetWallpaperUri(uriStr)
            if (themeSettings.isAutoTheme) {
                onExtractColorsFromWallpaper(uriStr)
            }
        }
    }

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
                    onPickFromGallery = { wallpaperLauncher.launch("image/*") },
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
                                text = "Palet Warna Manual UI",
                                color = colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        ColorHexRow(
                            label = "Background Utama",
                            hexValue = mainBgHex,
                            onValueChange = { mainBgHex = it }
                        )
                        ColorHexRow(
                            label = "Background Sekunder",
                            hexValue = secBgHex,
                            onValueChange = { secBgHex = it }
                        )
                        ColorHexRow(
                            label = "Panel Glass",
                            hexValue = glassHex,
                            onValueChange = { glassHex = it }
                        )
                        ColorHexRow(
                            label = "Primary Violet",
                            hexValue = violetHex,
                            onValueChange = { violetHex = it }
                        )
                        ColorHexRow(
                            label = "Electric Blue",
                            hexValue = blueHex,
                            onValueChange = { blueHex = it }
                        )
                        ColorHexRow(
                            label = "Accent Cyan",
                            hexValue = cyanHex,
                            onValueChange = { cyanHex = it }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onUpdateColors(mainBgHex, secBgHex, glassHex, violetHex, blueHex, cyanHex)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryViolet),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 10.dp)
                            ) {
                                Text(text = "Terapkan Warna", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = onResetDefaultTheme,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.glassPanel),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 10.dp)
                            ) {
                                Text(text = "Reset Default", color = colors.textPrimary, fontSize = 12.sp)
                            }
                        }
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
                            text = "Versi 1.0.0",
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
