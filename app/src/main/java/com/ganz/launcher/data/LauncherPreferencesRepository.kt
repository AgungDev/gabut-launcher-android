package com.ganz.launcher.data

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.graphics.drawable.toBitmap
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.palette.graphics.Palette
import com.ganz.launcher.core.design.widget.LauncherWidgetInfo
import com.ganz.launcher.core.design.widget.WidgetSize
import com.ganz.launcher.core.design.widget.WidgetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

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
        val KEY_WIDGETS = stringPreferencesKey("widgets_config")

        val defaultWidgets = listOf(
            LauncherWidgetInfo("w1", WidgetType.CLOCK_DATE, WidgetSize.MEDIUM, 1),
            LauncherWidgetInfo("w2", WidgetType.WEATHER, WidgetSize.SMALL, 1),
            LauncherWidgetInfo("w3", WidgetType.SEARCH_BAR, WidgetSize.FULL, 1),
            LauncherWidgetInfo("w4", WidgetType.FAVORITES, WidgetSize.MEDIUM, 1),
            LauncherWidgetInfo("w5", WidgetType.SHORTCUTS, WidgetSize.SMALL, 1),
            LauncherWidgetInfo("w6", WidgetType.RECENTS, WidgetSize.FULL, 1),
            LauncherWidgetInfo("w7", WidgetType.PERFORMANCE, WidgetSize.FULL, 0),
            LauncherWidgetInfo("w8", WidgetType.FAVORITES, WidgetSize.FULL, 2)
        )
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

    val widgetsFlow: Flow<List<LauncherWidgetInfo>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_WIDGETS] ?: ""
        if (raw.isBlank()) {
            defaultWidgets
        } else {
            try {
                raw.split(";").mapNotNull { itemStr ->
                    val parts = itemStr.split("|")
                    if (parts.size >= 4) {
                        LauncherWidgetInfo(
                            id = parts[0],
                            type = WidgetType.valueOf(parts[1]),
                            size = WidgetSize.valueOf(parts[2]),
                            pageIndex = parts[3].toIntOrNull() ?: 1
                        )
                    } else null
                }
            } catch (e: Exception) {
                defaultWidgets
            }
        }
    }

    suspend fun saveWidgets(widgets: List<LauncherWidgetInfo>) {
        val serialized = widgets.joinToString(";") { "${it.id}|${it.type.name}|${it.size.name}|${it.pageIndex}" }
        context.dataStore.edit { prefs ->
            prefs[KEY_WIDGETS] = serialized
        }
    }

    suspend fun setAutoTheme(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AUTO_THEME] = enabled
        }
    }

    suspend fun setWallpaperUri(uriString: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_WALLPAPER] = uriString
        }
    }

    suspend fun removeWallpaper() {
        context.dataStore.edit { prefs ->
            prefs[KEY_WALLPAPER] = ""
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

    @android.annotation.SuppressLint("MissingPermission")
    suspend fun extractAndApplyColorsFromWallpaper(uriString: String) {
        if (uriString.isBlank()) return
        withContext(Dispatchers.IO) {
            try {
                if (uriString.equals("system", ignoreCase = true)) {
                    val wm = android.app.WallpaperManager.getInstance(context)
                    var extractedNative = false

                    // 1. Try Native System Wallpaper Colors API (API 27+)
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                        try {
                            val wpColors = wm.getWallpaperColors(android.app.WallpaperManager.FLAG_SYSTEM)
                            if (wpColors != null) {
                                val primaryInt = wpColors.primaryColor.toArgb()
                                val secondaryInt = wpColors.secondaryColor?.toArgb() ?: primaryInt
                                val tertiaryInt = wpColors.tertiaryColor?.toArgb() ?: secondaryInt

                                val mainBgHex = String.format("#%06X", 0xFFFFFF and adjustColorBrightness(primaryInt, 0.10f))
                                val secBgHex = String.format("#%06X", 0xFFFFFF and adjustColorBrightness(primaryInt, 0.20f))
                                val violetHex = String.format("#%06X", 0xFFFFFF and secondaryInt)
                                val cyanHex = String.format("#%06X", 0xFFFFFF and tertiaryInt)

                                updateColors(
                                    mainBg = mainBgHex,
                                    secBg = secBgHex,
                                    glass = "#171B35",
                                    violet = violetHex,
                                    blue = "#287BFF",
                                    cyan = cyanHex
                                )
                                extractedNative = true
                            }
                        } catch (e: Exception) {
                            extractedNative = false
                        }
                    }

                    if (extractedNative) return@withContext

                    // 2. Fallback to bitmap Palette extraction
                    var loadedBmp: android.graphics.Bitmap? = null
                    try {
                        wm.getWallpaperFile(android.app.WallpaperManager.FLAG_SYSTEM)?.use { pfd ->
                            val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                            loadedBmp = BitmapFactory.decodeFileDescriptor(pfd.fileDescriptor, null, options)
                        }
                    } catch (e: Exception) {
                        loadedBmp = null
                    }

                    if (loadedBmp == null) {
                        val drawable = try {
                            wm.drawable ?: wm.peekDrawable() ?: wm.fastDrawable
                        } catch (e: Exception) {
                            try { wm.peekDrawable() ?: wm.fastDrawable } catch (e2: Exception) { null }
                        }
                        if (drawable is android.graphics.drawable.BitmapDrawable) {
                            loadedBmp = drawable.bitmap
                        } else if (drawable != null) {
                            loadedBmp = drawable.toBitmap(config = android.graphics.Bitmap.Config.ARGB_8888)
                        }
                    }

                    if (loadedBmp != null) {
                        extractColorsFromBitmap(loadedBmp!!)
                    }
                } else {
                    val uri = Uri.parse(uriString)
                    val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                    val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, options)
                    }
                    if (bitmap != null) {
                        extractColorsFromBitmap(bitmap)
                    }
                }
            } catch (e: Exception) {
                // Fail gracefully
            }
        }
    }

    private suspend fun extractColorsFromBitmap(bitmap: android.graphics.Bitmap) {
        val palette = Palette.from(bitmap).generate()

        val vibrant = palette.getVibrantColor(palette.getDominantColor(0xFF842BFF.toInt()))
        val darkVibrant = palette.getDarkVibrantColor(palette.getMutedColor(0xFF10152B.toInt()))
        val darkMuted = palette.getDarkMutedColor(palette.getDominantColor(0xFF050713.toInt()))
        val lightVibrant = palette.getLightVibrantColor(palette.getLightMutedColor(0xFF36CFFF.toInt()))

        val mainBgHex = String.format("#%06X", 0xFFFFFF and darkMuted)
        val secBgHex = String.format("#%06X", 0xFFFFFF and darkVibrant)
        val violetHex = String.format("#%06X", 0xFFFFFF and vibrant)
        val cyanHex = String.format("#%06X", 0xFFFFFF and lightVibrant)

        updateColors(
            mainBg = mainBgHex,
            secBg = secBgHex,
            glass = "#171B35",
            violet = violetHex,
            blue = "#287BFF",
            cyan = cyanHex
        )
    }

    private fun adjustColorBrightness(colorInt: Int, factor: Float): Int {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(colorInt, hsv)
        hsv[2] = (hsv[2] * factor).coerceIn(0.05f, 0.95f)
        if (hsv[1] < 0.1f) {
            hsv[1] = 0.25f
        }
        return android.graphics.Color.HSVToColor(hsv)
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

    suspend fun resetThemeToDefault() {
        context.dataStore.edit { prefs ->
            prefs[KEY_AUTO_THEME] = true
            prefs[KEY_MAIN_BG] = "#050713"
            prefs[KEY_SEC_BG] = "#10152B"
            prefs[KEY_GLASS_PANEL] = "#171B35"
            prefs[KEY_VIOLET] = "#842BFF"
            prefs[KEY_BLUE] = "#287BFF"
            prefs[KEY_CYAN] = "#36CFFF"
            prefs[KEY_WIDGETS] = ""
        }
    }
}
