package com.ganz.launcher.core.platform

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

@Immutable
data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable? = null,
    val iconBitmap: ImageBitmap? = null,
    val isSystemApp: Boolean = false,
    val isMediaApp: Boolean = false,
    val isGameApp: Boolean = false,
    val canUninstall: Boolean = !isSystemApp,
    val firstInstallTime: Long = 0L
) {
    val initialLetter: String = label.trimStart().firstOrNull()?.let { char ->
        val upper = char.uppercaseChar()
        if (upper in 'A'..'Z') upper.toString() else "#"
    } ?: "#"
}
