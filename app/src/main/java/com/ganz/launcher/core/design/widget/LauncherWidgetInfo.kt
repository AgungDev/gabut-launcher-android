package com.ganz.launcher.core.design.widget

import androidx.compose.runtime.Immutable

enum class WidgetType(val title: String) {
    CLOCK_DATE("Jam & Tanggal"),
    WEATHER("Cuaca Glass"),
    SEARCH_BAR("Bar Pencarian"),
    FAVORITES("Aplikasi Favorit"),
    SHORTCUTS("Panel Shortcut"),
    RECENTS("Aplikasi Terbaru"),
    PERFORMANCE("Ringkasan Performa")
}

enum class WidgetSize(val label: String) {
    SMALL("Kecil"),
    MEDIUM("Sedang"),
    FULL("Lebar Penuh")
}

@Immutable
data class LauncherWidgetInfo(
    val id: String,
    val type: WidgetType,
    val size: WidgetSize = WidgetSize.MEDIUM,
    val pageIndex: Int = 1
)
