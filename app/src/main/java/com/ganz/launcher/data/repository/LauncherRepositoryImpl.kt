package com.ganz.launcher.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import com.ganz.launcher.core.design.widget.LauncherWidgetInfo
import com.ganz.launcher.core.design.widget.WidgetSize
import com.ganz.launcher.core.design.widget.WidgetType
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.PinnedFavorites
import com.ganz.launcher.data.LauncherThemeSettings
import com.ganz.launcher.data.db.LauncherDatabase
import com.ganz.launcher.data.db.entity.FavoriteAppEntity
import com.ganz.launcher.data.db.entity.HomeItemEntity
import com.ganz.launcher.data.db.entity.RecentAppEntity
import com.ganz.launcher.data.db.entity.ThemeSettingsEntity
import com.ganz.launcher.data.db.entity.WidgetConfigEntity
import com.ganz.launcher.feature.home.model.HomeItemType
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LauncherRepositoryImpl(
    private val context: Context,
    private val database: LauncherDatabase
) : LauncherRepository {

    override val themeSettingsFlow: Flow<LauncherThemeSettings> =
        database.settingsDao().getThemeSettings().map { entity ->
            val e = entity ?: ThemeSettingsEntity()
            LauncherThemeSettings(
                isAutoTheme = e.isAutoTheme,
                mainBgHex = e.mainBgHex,
                secBgHex = e.secBgHex,
                glassPanelHex = e.glassPanelHex,
                violetHex = e.violetHex,
                blueHex = e.blueHex,
                cyanHex = e.cyanHex,
                wallpaperUri = e.wallpaperUri
            )
        }

    override val favoritesFlow: Flow<Set<String>> =
        database.favoriteAppDao().getFavoriteApps().map { list ->
            if (list.isEmpty()) {
                setOf(
                    "com.google.android.youtube",
                    "com.whatsapp",
                    "com.android.chrome",
                    "com.android.vending"
                )
            } else {
                list.map { it.packageName }.toSet()
            }
        }

    override val recentsFlow: Flow<List<String>> =
        database.recentAppDao().getRecentApps().map { list ->
            list.map { it.packageName }
        }

    override val dockFlow: Flow<List<String>> =
        database.dockAppDao().getDockApps().map { list ->
            if (list.isEmpty()) {
                listOf(
                    "com.android.dialer",
                    "com.android.mms",
                    "app_drawer_action",
                    "com.android.camera",
                    "com.android.settings"
                )
            } else {
                list.map { it.packageName }
            }
        }

    override val widgetsFlow: Flow<List<LauncherWidgetInfo>> =
        database.widgetConfigDao().getWidgetConfigs().map { list ->
            list.mapNotNull { entity ->
                try {
                    LauncherWidgetInfo(
                        id = entity.widgetId,
                        type = WidgetType.valueOf(entity.widgetType),
                        size = WidgetSize.valueOf(entity.widgetSize),
                        pageIndex = entity.pageIndex
                    )
                } catch (e: Exception) {
                    null
                }
            }
        }

    override val homeItemsFlow: Flow<List<HomeWorkspaceItem>> =
        database.homeItemDao().getHomeItems().map { entities ->
            entities.mapNotNull { entity -> entity.toDomainModel() }
        }

    override suspend fun saveWidgets(widgets: List<LauncherWidgetInfo>) {
        withContext(Dispatchers.IO) {
            val entities = widgets.mapIndexed { index, w ->
                WidgetConfigEntity(
                    widgetId = w.id,
                    widgetType = w.type.name,
                    widgetSize = w.size.name,
                    pageIndex = w.pageIndex,
                    displayOrder = index
                )
            }
            database.widgetConfigDao().clearAll()
            database.widgetConfigDao().saveWidgetConfigs(entities)
        }
    }

    override suspend fun saveHomeItems(items: List<HomeWorkspaceItem>) {
        withContext(Dispatchers.IO) {
            val entities = items.mapIndexed { index, item ->
                item.copy(orderIndex = index).toEntity()
            }
            database.homeItemDao().clearAll()
            database.homeItemDao().upsertAll(entities)
        }
    }

    override suspend fun upsertHomeItem(item: HomeWorkspaceItem) {
        withContext(Dispatchers.IO) {
            database.homeItemDao().upsertHomeItem(item.toEntity())
        }
    }

    override suspend fun deleteHomeItem(id: String) {
        withContext(Dispatchers.IO) {
            database.homeItemDao().deleteById(id)
        }
    }

    override suspend fun seedDefaultGameFolderIfNeeded(installedApps: List<AppInfo>) {
        withContext(Dispatchers.IO) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (prefs.getBoolean(KEY_GAME_FOLDER_SEEDED, false)) {
                val existingGameFolder = database.homeItemDao().getById(DEFAULT_GAME_FOLDER_ID)
                if (existingGameFolder != null && (existingGameFolder.colSpan != 1 || existingGameFolder.rowSpan != 1)) {
                    database.homeItemDao().upsertHomeItem(
                        existingGameFolder.copy(colSpan = 1, rowSpan = 1)
                    )
                }
                return@withContext
            }

            val gamePackages = installedApps
                .filter { it.isGameApp }
                .map { it.packageName }
                .distinct()

            if (database.homeItemDao().getById(DEFAULT_GAME_FOLDER_ID) == null) {
                val gameFolder = HomeWorkspaceItem(
                    id = DEFAULT_GAME_FOLDER_ID,
                    type = HomeItemType.FOLDER,
                    pageIndex = 1,
                    colSpan = 1,
                    rowSpan = 1,
                    orderIndex = 0,
                    gridCol = 0,
                    gridRow = 0,
                    folderTitle = "Game",
                    folderPackages = gamePackages
                )
                database.homeItemDao().upsertHomeItem(gameFolder.toEntity())
            }

            prefs.edit().putBoolean(KEY_GAME_FOLDER_SEEDED, true).apply()
        }
    }

    override suspend fun syncNewGameToDefaultFolderIfPresent(
        packageName: String,
        installedApps: List<AppInfo>
    ) {
        if (packageName.isBlank()) return
        withContext(Dispatchers.IO) {
            val isGame = installedApps.firstOrNull { it.packageName == packageName }?.isGameApp == true
            if (!isGame) return@withContext

            val existing = database.homeItemDao().getById(DEFAULT_GAME_FOLDER_ID) ?: return@withContext
            val domain = existing.toDomainModel() ?: return@withContext
            if (domain.type != HomeItemType.FOLDER) return@withContext
            if (domain.folderPackages.contains(packageName)) return@withContext

            val updated = domain.copy(folderPackages = (domain.folderPackages + packageName).distinct())
            database.homeItemDao().upsertHomeItem(updated.toEntity())
        }
    }

    companion object {
        private const val PREFS_NAME = "gabut_launcher_prefs"
        private const val KEY_GAME_FOLDER_SEEDED = "default_game_folder_seeded_v1"
        const val DEFAULT_GAME_FOLDER_ID = "default_gabut_game_folder"
    }

    override suspend fun setAutoTheme(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            val current = getOrCreateCurrentSettings()
            database.settingsDao().updateAutoTheme(enabled)
            if (enabled) {
                val uriToExtract = if (current.wallpaperUri.isNotBlank()) current.wallpaperUri else "system"
                extractAndApplyColorsFromWallpaper(uriToExtract)
            } else {
                database.settingsDao().resetColorsToDefault()
            }
        }
    }

    override suspend fun setWallpaperUri(uriString: String) {
        withContext(Dispatchers.IO) {
            getOrCreateCurrentSettings()
            database.settingsDao().updateWallpaperUri(uriString)
        }
    }

    override suspend fun removeWallpaper() {
        withContext(Dispatchers.IO) {
            getOrCreateCurrentSettings()
            database.settingsDao().resetColorsAndWallpaperToDefault()
        }
    }

    override suspend fun updateColors(
        mainBg: String,
        secBg: String,
        glass: String,
        violet: String,
        blue: String,
        cyan: String
    ) {
        withContext(Dispatchers.IO) {
            getOrCreateCurrentSettings()
            database.settingsDao().updateColors(
                mainBg = mainBg,
                secBg = secBg,
                glass = glass,
                violet = violet,
                blue = blue,
                cyan = cyan
            )
        }
    }

    @android.annotation.SuppressLint("MissingPermission")
    override suspend fun extractAndApplyColorsFromWallpaper(uriString: String) {
        if (uriString.isBlank()) return
        withContext(Dispatchers.IO) {
            try {
                if (uriString.equals("system", ignoreCase = true)) {
                    val wm = android.app.WallpaperManager.getInstance(context)
                    var extractedNative = false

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

                                database.settingsDao().updateExtractedColors(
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

                    var loadedBmp: Bitmap? = null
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
                            loadedBmp = drawable.toBitmap(config = Bitmap.Config.ARGB_8888)
                        }
                    }

                    if (loadedBmp != null) {
                        extractColorsFromBitmap(loadedBmp!!)
                    }
                } else {
                    val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                    val bitmap = context.assets.open("bg.png").use { stream ->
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

    private suspend fun extractColorsFromBitmap(bitmap: Bitmap) {
        val palette = Palette.from(bitmap).generate()

        val vibrant = palette.getVibrantColor(palette.getDominantColor(0xFF842BFF.toInt()))
        val darkVibrant = palette.getDarkVibrantColor(palette.getMutedColor(0xFF10152B.toInt()))
        val darkMuted = palette.getDarkMutedColor(palette.getDominantColor(0xFF050713.toInt()))
        val lightVibrant = palette.getLightVibrantColor(palette.getLightMutedColor(0xFF36CFFF.toInt()))

        val mainBgHex = String.format("#%06X", 0xFFFFFF and darkMuted)
        val secBgHex = String.format("#%06X", 0xFFFFFF and darkVibrant)
        val violetHex = String.format("#%06X", 0xFFFFFF and vibrant)
        val cyanHex = String.format("#%06X", 0xFFFFFF and lightVibrant)

        database.settingsDao().updateExtractedColors(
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

    override suspend fun setFavorites(favorites: Set<String>) {
        withContext(Dispatchers.IO) {
            val ordered = favorites.sortedWith(
                compareBy<String> { if (PinnedFavorites.isPinnedPackage(it)) 0 else 1 }
            )
            val entities = ordered.mapIndexed { index, pkg -> FavoriteAppEntity(pkg, index) }
            database.favoriteAppDao().clearAll()
            database.favoriteAppDao().saveAllFavorites(entities)
        }
    }

    override suspend fun addFavorite(packageName: String) {
        withContext(Dispatchers.IO) {
            database.favoriteAppDao().addFavorite(FavoriteAppEntity(packageName))
        }
    }

    override suspend fun removeFavorite(packageName: String) {
        if (PinnedFavorites.isPinnedPackage(packageName)) return
        withContext(Dispatchers.IO) {
            database.favoriteAppDao().removeFavorite(packageName)
        }
    }

    override suspend fun addRecentApp(packageName: String) {
        if (packageName == "app_drawer_action" || packageName.contains("launcher")) return
        withContext(Dispatchers.IO) {
            database.recentAppDao().insertRecent(
                RecentAppEntity(
                    packageName = packageName,
                    lastLaunchedTimestamp = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun resetThemeToDefault() {
        withContext(Dispatchers.IO) {
            database.settingsDao().resetColorsAndWallpaperToDefault()
            database.widgetConfigDao().clearAll()
        }
    }

    private suspend fun getOrCreateCurrentSettings(): ThemeSettingsEntity {
        val current = database.settingsDao().getThemeSettingsDirect()
        if (current == null) {
            val defaultSettings = ThemeSettingsEntity()
            database.settingsDao().saveThemeSettings(defaultSettings)
            return defaultSettings
        }
        return current
    }

    private fun HomeItemEntity.toDomainModel(): HomeWorkspaceItem? {
        val parsedType = try {
            HomeItemType.valueOf(itemType)
        } catch (e: Exception) {
            return null
        }
        val pkgs = if (folderPackagesCsv.isBlank()) {
            emptyList()
        } else {
            folderPackagesCsv.split("|").filter { it.isNotBlank() }
        }
        return HomeWorkspaceItem(
            id = id,
            type = parsedType,
            pageIndex = pageIndex.coerceAtLeast(0),
            colSpan = if (parsedType == HomeItemType.FOLDER) 1 else colSpan.coerceIn(1, 6),
            rowSpan = if (parsedType == HomeItemType.FOLDER) 1 else rowSpan.coerceIn(1, 4),
            orderIndex = orderIndex,
            gridCol = gridCol,
            gridRow = gridRow,
            packageName = packageName,
            folderTitle = folderTitle,
            folderPackages = pkgs,
            appWidgetId = appWidgetId,
            widgetProviderComponent = widgetProviderComponent,
            widgetLabel = widgetLabel
        )
    }

    private fun HomeWorkspaceItem.toEntity(): HomeItemEntity {
        return HomeItemEntity(
            id = id,
            itemType = type.name,
            pageIndex = pageIndex.coerceAtLeast(0),
            colSpan = if (type == HomeItemType.FOLDER) 1 else colSpan.coerceIn(1, 6),
            rowSpan = if (type == HomeItemType.FOLDER) 1 else rowSpan.coerceIn(1, 4),
            orderIndex = orderIndex,
            gridCol = gridCol,
            gridRow = gridRow,
            packageName = packageName,
            folderTitle = folderTitle,
            folderPackagesCsv = folderPackages.distinct().joinToString("|"),
            appWidgetId = appWidgetId,
            widgetProviderComponent = widgetProviderComponent,
            widgetLabel = widgetLabel
        )
    }
}
