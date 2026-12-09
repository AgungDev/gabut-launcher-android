package com.ganz.launcher.feature.settings

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.R
import com.ganz.launcher.core.design.theme.FuturisticBackground
import com.ganz.launcher.core.design.theme.GlassButton
import com.ganz.launcher.core.design.theme.GlassCard
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.data.LauncherThemeSettings

@Composable
fun SettingsView(
    themeSettings: LauncherThemeSettings,
    onUpdateAutoTheme: (Boolean) -> Unit,
    onUpdateColors: (String, String, String, String, String, String) -> Unit,
    onSetWallpaperUri: (String) -> Unit,
    onResetDefaultTheme: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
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
            onSetWallpaperUri(it.toString())
            // Automatic wallpaper color extraction fallback
            if (themeSettings.isAutoTheme) {
                try {
                    val inputStream = context.contentResolver.openInputStream(it)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream?.close()
                    bitmap?.let { b ->
                        val sampleColor = b.getPixel(b.width / 2, b.height / 2)
                        val hex = String.format("#%06X", 0xFFFFFF and sampleColor)
                        onUpdateColors(
                            "#050713",
                            "#10152B",
                            "#171B35",
                            hex,
                            "#287BFF",
                            "#36CFFF"
                        )
                    }
                } catch (e: Exception) {
                    // Fail gracefully
                }
            }
        }
    }

    FuturisticBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Header Bar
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
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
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
                // Section 1: Visual Theme Mode
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ColorLens,
                                    contentDescription = "Theme Mode",
                                    tint = colors.primaryViolet,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Warna Otomatis Wallpaper",
                                        color = colors.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Ekstrak tema visual secara otomatis dari wallpaper",
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Switch(
                                checked = themeSettings.isAutoTheme,
                                onCheckedChange = onUpdateAutoTheme,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = colors.primaryViolet,
                                    uncheckedThumbColor = colors.textSecondary,
                                    uncheckedTrackColor = colors.glassPanel
                                )
                            )
                        }
                    }
                }

                // Section 2: Color Palette Settings
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Palette",
                                tint = colors.electricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Palet Warna Manual",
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

                        Spacer(modifier = Modifier.height(12.dp))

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
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "Terapkan Warna", color = Color.White, fontSize = 13.sp)
                            }

                            Button(
                                onClick = onResetDefaultTheme,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.glassPanel),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "Reset Default", color = colors.textPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Section 3: Wallpaper
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Wallpaper,
                                contentDescription = "Wallpaper",
                                tint = colors.accentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Wallpaper Launcher",
                                color = colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { wallpaperLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.electricBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Pilih Wallpaper Dari Galeri", color = Color.White, fontSize = 13.sp)
                        }
                    }
                }

                // Section 4: Default Launcher Setting
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Default Launcher",
                                tint = colors.primaryViolet,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Launcher Default System",
                                    color = colors.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Atur GABUT Launcher sebagai launcher default HP",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    val intent = Intent(Settings.ACTION_SETTINGS).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primaryViolet),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Buka Pengaturan Launcher Default", color = Color.White, fontSize = 13.sp)
                        }
                    }
                }

                // Section 5: About GABUT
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
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "GABUT LAUNCHER",
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Versi 1.0.0",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Great Apps, Beautifully Unified Today.",
                            color = colors.primaryViolet,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ColorHexRow(
    label: String,
    hexValue: String,
    onValueChange: (String) -> Unit
) {
    val colors = LocalCustomColors.current
    val parsedColor = remember(hexValue) {
        try {
            Color(android.graphics.Color.parseColor(hexValue))
        } catch (e: Exception) {
            colors.primaryViolet
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(parsedColor)
                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                color = colors.textPrimary,
                fontSize = 13.sp
            )
        }

        OutlinedTextField(
            value = hexValue,
            onValueChange = onValueChange,
            modifier = Modifier.width(120.dp),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(
                color = colors.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primaryViolet,
                unfocusedBorderColor = colors.glassBorder
            )
        )
    }
}
