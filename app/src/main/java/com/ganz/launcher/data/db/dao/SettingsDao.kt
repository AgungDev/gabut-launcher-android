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
}
