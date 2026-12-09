package com.ganz.launcher.core.design.theme

import androidx.compose.ui.graphics.Color

val DarkMainBackground = Color(0xFF050713)
val DarkSecondaryBackground = Color(0xFF10152B)
val DarkGlassPanel = Color(0xCC171B35) // semi-transparent glass
val PrimaryViolet = Color(0xFF842BFF)
val ElectricBlue = Color(0xFF287BFF)
val AccentCyan = Color(0xFF36CFFF)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFA8AAC4)

val GlassBorderColor = Color(0x26FFFFFF)
val GlassGlowColor = Color(0x40842BFF)

data class CustomLauncherColors(
    val mainBackground: Color = DarkMainBackground,
    val secondaryBackground: Color = DarkSecondaryBackground,
    val glassPanel: Color = DarkGlassPanel,
    val primaryViolet: Color = PrimaryViolet,
    val electricBlue: Color = ElectricBlue,
    val accentCyan: Color = AccentCyan,
    val textPrimary: Color = TextPrimary,
    val textSecondary: Color = TextSecondary,
    val glassBorder: Color = GlassBorderColor
)

fun parseColorSafely(hex: String, defaultColor: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        defaultColor
    }
}

