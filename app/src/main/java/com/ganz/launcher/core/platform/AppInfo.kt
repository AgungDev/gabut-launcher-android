package com.ganz.launcher.core.platform

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable? = null,
    val isSystemApp: Boolean = false,
    val isMediaApp: Boolean = false,
    val firstInstallTime: Long = 0L
)
