package com.ganz.launcher.core.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalCustomColors = staticCompositionLocalOf { CustomLauncherColors() }

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryViolet,
    secondary = ElectricBlue,
    tertiary = AccentCyan,
    background = DarkMainBackground,
    surface = DarkSecondaryBackground,
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun GabutLauncherTheme(
    customColors: CustomLauncherColors = CustomLauncherColors(),
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = customColors.primaryViolet,
        secondary = customColors.electricBlue,
        tertiary = customColors.accentCyan,
        background = customColors.mainBackground,
        surface = customColors.secondaryBackground,
        onPrimary = customColors.textPrimary,
        onSecondary = customColors.textPrimary,
        onBackground = customColors.textPrimary,
        onSurface = customColors.textPrimary
    )

    CompositionLocalProvider(LocalCustomColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
