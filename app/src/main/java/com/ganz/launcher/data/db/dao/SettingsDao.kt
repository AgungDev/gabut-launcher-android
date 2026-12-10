package com.ganz.launcher.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ganz.launcher.data.db.entity.ThemeSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {
    @Query("SELECT * FROM theme_settings WHERE id = 1 LIMIT 1")
    fun getThemeSettings(): Flow<ThemeSettingsEntity?>

    @Query("SELECT * FROM theme_settings WHERE id = 1 LIMIT 1")
    suspend fun getThemeSettingsDirect(): ThemeSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveThemeSettings(settings: ThemeSettingsEntity)

    @Query("UPDATE theme_settings SET wallpaperUri = :uri WHERE id = 1")
    suspend fun updateWallpaperUri(uri: String)

    @Query("UPDATE theme_settings SET isAutoTheme = :isAutoTheme WHERE id = 1")
    suspend fun updateAutoTheme(isAutoTheme: Boolean)

    @Query("UPDATE theme_settings SET isAutoTheme = 0, mainBgHex = :mainBg, secBgHex = :secBg, glassPanelHex = :glass, violetHex = :violet, blueHex = :blue, cyanHex = :cyan WHERE id = 1")
    suspend fun updateColors(mainBg: String, secBg: String, glass: String, violet: String, blue: String, cyan: String)

    @Query("UPDATE theme_settings SET mainBgHex = :mainBg, secBgHex = :secBg, glassPanelHex = :glass, violetHex = :violet, blueHex = :blue, cyanHex = :cyan WHERE id = 1")
    suspend fun updateExtractedColors(mainBg: String, secBg: String, glass: String, violet: String, blue: String, cyan: String)

    @Query("UPDATE theme_settings SET wallpaperUri = '', mainBgHex = '#050713', secBgHex = '#10152B', glassPanelHex = '#171B35', violetHex = '#842BFF', blueHex = '#287BFF', cyanHex = '#36CFFF' WHERE id = 1")
    suspend fun resetColorsAndWallpaperToDefault()

    @Query("UPDATE theme_settings SET mainBgHex = '#050713', secBgHex = '#10152B', glassPanelHex = '#171B35', violetHex = '#842BFF', blueHex = '#287BFF', cyanHex = '#36CFFF' WHERE id = 1")
    suspend fun resetColorsToDefault()
}
