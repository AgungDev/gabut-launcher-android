package com.ganz.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gabut_launcher_prefs")

data class LauncherThemeSettings(
    val isAutoTheme: Boolean = true,
    val mainBgHex: String = "#050713",
    val secBgHex: String = "#10152B",
    val glassPanelHex: String = "#171B35",
    val violetHex: String = "#842BFF",
    val blueHex: String = "#287BFF",
    val cyanHex: String = "#36CFFF",
    val wallpaperUri: String = ""
)

class LauncherPreferencesRepository(private val context: Context) {

    companion object {
        val KEY_AUTO_THEME = booleanPreferencesKey("is_auto_theme")
        val KEY_MAIN_BG = stringPreferencesKey("main_bg_hex")
        val KEY_SEC_BG = stringPreferencesKey("sec_bg_hex")
        val KEY_GLASS_PANEL = stringPreferencesKey("glass_panel_hex")
        val KEY_VIOLET = stringPreferencesKey("violet_hex")
        val KEY_BLUE = stringPreferencesKey("blue_hex")
        val KEY_CYAN = stringPreferencesKey("cyan_hex")
        val KEY_FAVORITES = stringSetPreferencesKey("favorites_set")
        val KEY_RECENTS = stringPreferencesKey("recents_list_csv")
        val KEY_DOCK = stringPreferencesKey("dock_list_csv")
        val KEY_WALLPAPER = stringPreferencesKey("wallpaper_uri")
    }

    val themeSettingsFlow: Flow<LauncherThemeSettings> = context.dataStore.data.map { prefs ->
        LauncherThemeSettings(
            isAutoTheme = prefs[KEY_AUTO_THEME] ?: true,
            mainBgHex = prefs[KEY_MAIN_BG] ?: "#050713",
            secBgHex = prefs[KEY_SEC_BG] ?: "#10152B",
            glassPanelHex = prefs[KEY_GLASS_PANEL] ?: "#171B35",
            violetHex = prefs[KEY_VIOLET] ?: "#842BFF",
            blueHex = prefs[KEY_BLUE] ?: "#287BFF",
            cyanHex = prefs[KEY_CYAN] ?: "#36CFFF",
            wallpaperUri = prefs[KEY_WALLPAPER] ?: ""
        )
    }

    val favoritesFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[KEY_FAVORITES] ?: setOf(
            "com.google.android.youtube",
            "com.whatsapp",
            "com.android.chrome",
            "com.android.vending"
        )
    }

    val recentsFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val csv = prefs[KEY_RECENTS] ?: ""
        if (csv.isBlank()) emptyList() else csv.split(",")
    }

    val dockFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val csv = prefs[KEY_DOCK] ?: ""
        if (csv.isBlank()) {
            listOf(
                "com.android.dialer",
                "com.android.mms",
                "app_drawer_action",
                "com.android.camera",
                "com.android.settings"
            )
        } else {
            csv.split(",")
        }
    }

    suspend fun setAutoTheme(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AUTO_THEME] = enabled
        }
    }

    suspend fun updateColors(
        mainBg: String,
        secBg: String,
        glass: String,
        violet: String,
        blue: String,
        cyan: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_MAIN_BG] = mainBg
            prefs[KEY_SEC_BG] = secBg
            prefs[KEY_GLASS_PANEL] = glass
            prefs[KEY_VIOLET] = violet
            prefs[KEY_BLUE] = blue
            prefs[KEY_CYAN] = cyan
            prefs[KEY_AUTO_THEME] = false
        }
    }

    suspend fun setFavorites(favorites: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[KEY_FAVORITES] = favorites
        }
    }

    suspend fun addFavorite(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_FAVORITES] ?: emptySet()
            prefs[KEY_FAVORITES] = current + packageName
        }
    }

    suspend fun removeFavorite(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_FAVORITES] ?: emptySet()
            prefs[KEY_FAVORITES] = current - packageName
        }
    }

    suspend fun addRecentApp(packageName: String) {
        if (packageName == "app_drawer_action" || packageName.contains("launcher")) return
        context.dataStore.edit { prefs ->
            val csv = prefs[KEY_RECENTS] ?: ""
            val list = if (csv.isBlank()) mutableListOf() else csv.split(",").toMutableList()
            list.remove(packageName)
            list.add(0, packageName)
            if (list.size > 10) {
                list.subList(10, list.size).clear()
            }
            prefs[KEY_RECENTS] = list.joinToString(",")
        }
    }

    suspend fun setWallpaperUri(uriString: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_WALLPAPER] = uriString
        }
    }

    suspend fun resetThemeToDefault() {
        context.dataStore.edit { prefs ->
            prefs[KEY_AUTO_THEME] = true
            prefs[KEY_MAIN_BG] = "#050713"
            prefs[KEY_SEC_BG] = "#10152B"
            prefs[KEY_GLASS_PANEL] = "#171B35"
            prefs[KEY_VIOLET] = "#842BFF"
            prefs[KEY_BLUE] = "#287BFF"
            prefs[KEY_CYAN] = "#36CFFF"
            prefs[KEY_WALLPAPER] = ""
        }
    }
}
