package com.ganz.launcher.feature.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ganz.launcher.core.design.theme.GlassCard
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.parseColorSafely

@Composable
fun ColorHexRow(
    label: String,
    hexValue: String,
    onValueChange: (String) -> Unit
) {
    val colors = LocalCustomColors.current
    var showPicker by remember { mutableStateOf(false) }
    val parsedColor = remember(hexValue) {
        parseColorSafely(hexValue, colors.primaryViolet)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { showPicker = true }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(parsedColor)
                    .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(colors.glassPanel.copy(alpha = 0.7f))
                .border(1.dp, colors.glassBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = hexValue.uppercase(),
                color = colors.accentCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }

    if (showPicker) {
        ColorPickerDialog(
            title = "Pilih Warna - $label",
            initialHex = hexValue,
            onColorSelected = onValueChange,
            onDismissRequest = { showPicker = false }
        )
    }
}

@Composable
fun ColorPickerDialog(
    title: String,
    initialHex: String,
    onColorSelected: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    val colors = LocalCustomColors.current
    val initialHsv = remember(initialHex) { parseHsvFromHex(initialHex, colors.primaryViolet) }

    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }

    val currentSelectedColor = remember(hue, saturation, value) {
        hsvToColor(hue, saturation, value)
    }
    val currentHex = remember(currentSelectedColor) {
        colorToHex(currentSelectedColor)
    }

    val presets = listOf(
        "#050713", "#10152B", "#171B35", "#842BFF",
        "#287BFF", "#36CFFF", "#FF0055", "#FF5500",
        "#FFCC00", "#00E676", "#00B0FF", "#FFFFFF"
    )

    Dialog(onDismissRequest = onDismissRequest) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            cornerRadius = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Color preview badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassPanel.copy(alpha = 0.6f))
                        .padding(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(currentSelectedColor)
                            .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = currentHex,
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Preset Swatches Grid
                Text(
                    text = "Preset Warna",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    presets.take(6).forEach { hex ->
                        val presetColor = parseColorSafely(hex, Color.Magenta)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(presetColor)
                                .border(
                                    if (currentHex.equals(hex, ignoreCase = true)) 2.5.dp else 1.dp,
                                    if (currentHex.equals(hex, ignoreCase = true)) colors.accentCyan else Color.White.copy(alpha = 0.3f),
                                    CircleShape
                                )
                                .clickable {
                                    val hsv = parseHsvFromHex(hex, presetColor)
                                    hue = hsv[0]
                                    saturation = hsv[1]
                                    value = hsv[2]
                                }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    presets.drop(6).take(6).forEach { hex ->
                        val presetColor = parseColorSafely(hex, Color.Magenta)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(presetColor)
                                .border(
                                    if (currentHex.equals(hex, ignoreCase = true)) 2.5.dp else 1.dp,
                                    if (currentHex.equals(hex, ignoreCase = true)) colors.accentCyan else Color.White.copy(alpha = 0.3f),
                                    CircleShape
                                )
                                .clickable {
                                    val hsv = parseHsvFromHex(hex, presetColor)
                                    hue = hsv[0]
                                    saturation = hsv[1]
                                    value = hsv[2]
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // HSV Sliders
                Text(
                    text = "Kustomisasi Warna",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Hue Slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Warna", color = colors.textPrimary, fontSize = 11.sp, modifier = Modifier.width(65.dp))
                    Slider(
                        value = hue,
                        onValueChange = { hue = it },
                        valueRange = 0f..360f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = colors.accentCyan, activeTrackColor = colors.primaryViolet)
                    )
                }

                // Saturation Slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Kepekatan", color = colors.textPrimary, fontSize = 11.sp, modifier = Modifier.width(65.dp))
                    Slider(
                        value = saturation,
                        onValueChange = { saturation = it },
                        valueRange = 0f..1f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = colors.accentCyan, activeTrackColor = colors.electricBlue)
                    )
                }

                // Value/Brightness Slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Kecerahan", color = colors.textPrimary, fontSize = 11.sp, modifier = Modifier.width(65.dp))
                    Slider(
                        value = value,
                        onValueChange = { value = it },
                        valueRange = 0f..1f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = colors.accentCyan, activeTrackColor = colors.electricBlue)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismissRequest,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.glassPanel),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Batal", color = colors.textPrimary, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            onColorSelected(currentHex)
                            onDismissRequest()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryViolet),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Pilih Warna", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun colorToHex(color: Color): String {
    val red = (color.red * 255).toInt().coerceIn(0, 255)
    val green = (color.green * 255).toInt().coerceIn(0, 255)
    val blue = (color.blue * 255).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", red, green, blue)
}

private fun parseHsvFromHex(hex: String, defaultColor: Color): FloatArray {
    val result = FloatArray(3)
    try {
        val parsedInt = android.graphics.Color.parseColor(hex)
        android.graphics.Color.colorToHSV(parsedInt, result)
    } catch (e: Exception) {
        val defaultInt = ((defaultColor.red * 255).toInt() shl 16) or
                ((defaultColor.green * 255).toInt() shl 8) or
                (defaultColor.blue * 255).toInt()
        android.graphics.Color.colorToHSV(defaultInt, result)
    }
    return result
}

private fun hsvToColor(hue: Float, saturation: Float, value: Float): Color {
    val hsv = floatArrayOf(hue, saturation, value)
    val colorInt = android.graphics.Color.HSVToColor(hsv)
    return Color(colorInt)
}
