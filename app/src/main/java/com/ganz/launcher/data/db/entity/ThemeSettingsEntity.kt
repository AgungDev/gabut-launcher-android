package com.ganz.launcher.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "theme_settings")
data class ThemeSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val isAutoTheme: Boolean = true,
    val mainBgHex: String = "#050713",
    val secBgHex: String = "#10152B",
    val glassPanelHex: String = "#171B35",
    val violetHex: String = "#842BFF",
    val blueHex: String = "#287BFF",
    val cyanHex: String = "#36CFFF",
    val wallpaperUri: String = ""
)
