package com.ganz.launcher.data.repository

import com.ganz.launcher.core.design.widget.LauncherWidgetInfo
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.data.LauncherThemeSettings
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import kotlinx.coroutines.flow.Flow

interface LauncherRepository {
    val themeSettingsFlow: Flow<LauncherThemeSettings>
    val favoritesFlow: Flow<Set<String>>
    val recentsFlow: Flow<List<String>>
    val dockFlow: Flow<List<String>>
    val widgetsFlow: Flow<List<LauncherWidgetInfo>>
    val homeItemsFlow: Flow<List<HomeWorkspaceItem>>

    suspend fun saveWidgets(widgets: List<LauncherWidgetInfo>)
    suspend fun saveHomeItems(items: List<HomeWorkspaceItem>)
    suspend fun upsertHomeItem(item: HomeWorkspaceItem)
    suspend fun deleteHomeItem(id: String)
    suspend fun seedDefaultGameFolderIfNeeded(installedApps: List<AppInfo>)
    suspend fun syncNewGameToDefaultFolderIfPresent(packageName: String, installedApps: List<AppInfo>)
    suspend fun setAutoTheme(enabled: Boolean)
    suspend fun setWallpaperUri(uriString: String)
    suspend fun removeWallpaper()
    suspend fun updateColors(
        mainBg: String,
        secBg: String,
        glass: String,
        violet: String,
        blue: String,
        cyan: String
    )
    suspend fun extractAndApplyColorsFromWallpaper(uriString: String)
    suspend fun setFavorites(favorites: Set<String>)
    suspend fun addFavorite(packageName: String)
    suspend fun removeFavorite(packageName: String)
    suspend fun addRecentApp(packageName: String)
    suspend fun resetThemeToDefault()
}
