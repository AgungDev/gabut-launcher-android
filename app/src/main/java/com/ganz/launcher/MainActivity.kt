package com.ganz.launcher

import android.app.WallpaperManager
import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.core.view.WindowCompat
import com.ganz.launcher.core.design.theme.CustomLauncherColors
import com.ganz.launcher.core.design.theme.DarkGlassPanel
import com.ganz.launcher.core.design.theme.DarkMainBackground
import com.ganz.launcher.core.design.theme.DarkSecondaryBackground
import com.ganz.launcher.core.design.theme.GabutLauncherTheme
import com.ganz.launcher.core.design.theme.GlassBorderColor
import com.ganz.launcher.core.design.theme.PrimaryViolet
import com.ganz.launcher.core.design.theme.TextPrimary
import com.ganz.launcher.core.design.theme.TextSecondary
import com.ganz.launcher.core.design.theme.parseColorSafely
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.LauncherAdminReceiver
import com.ganz.launcher.core.platform.PackageManagerHelper
import com.ganz.launcher.data.LauncherThemeSettings
import com.ganz.launcher.data.repository.LauncherRepository
import com.ganz.launcher.feature.home.HomeAppDrawerContainer
import com.ganz.launcher.feature.lockscreen.LockScreenView
import com.ganz.launcher.feature.settings.SettingsView
import com.ganz.launcher.feature.weather.WeatherService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    companion object {
        const val SCREEN_LOCK = 0
        const val SCREEN_HOME = 1
        const val SCREEN_APPDRAWER = 2
        const val SCREEN_SETTINGS = 3
    }

    private lateinit var repository: LauncherRepository
    private lateinit var weatherService: WeatherService
    private val currentScreenState = mutableIntStateOf(SCREEN_HOME)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        currentScreenState.intValue = SCREEN_HOME
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = com.ganz.launcher.di.AppContainerProvider.getContainer(applicationContext)
        repository = appContainer.repository
        weatherService = appContainer.weatherService

        setContent {
            val scope = rememberCoroutineScope()
            val density = LocalDensity.current

            val statusBarTopDp = with(density) {
                WindowInsets.statusBars.getTop(density).toDp()
            }
            val navBarBottomDp = with(density) {
                WindowInsets.navigationBars.getBottom(density).toDp()
            }

            var currentScreen by remember { currentScreenState }
            var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }

            val themeSettings by repository.themeSettingsFlow.collectAsState(initial = LauncherThemeSettings())
            val favorites by repository.favoritesFlow.collectAsState(initial = emptySet())
            val recents by repository.recentsFlow.collectAsState(initial = emptyList())
            val widgetsList by repository.widgetsFlow.collectAsState(initial = emptyList())

            val customColors = remember(themeSettings) {
                CustomLauncherColors(
                    mainBackground = parseColorSafely(themeSettings.mainBgHex, DarkMainBackground),
                    secondaryBackground = parseColorSafely(themeSettings.secBgHex, DarkSecondaryBackground),
                    glassPanel = parseColorSafely(themeSettings.glassPanelHex, DarkGlassPanel),
                    primaryViolet = parseColorSafely(themeSettings.violetHex, PrimaryViolet),
                    electricBlue = parseColorSafely(themeSettings.blueHex, Color(0xFF287BFF)),
                    accentCyan = parseColorSafely(themeSettings.cyanHex, Color(0xFF36CFFF)),
                    textPrimary = TextPrimary,
                    textSecondary = TextSecondary,
                    glassBorder = GlassBorderColor
                )
            }

            val isDarkTheme = remember(customColors.mainBackground) {
                val red = customColors.mainBackground.red
                val green = customColors.mainBackground.green
                val blue = customColors.mainBackground.blue
                val luminance = 0.299f * red + 0.587f * green + 0.114f * blue
                luminance < 0.5f
            }

            DisposableEffect(isDarkTheme) {
                val statusBarStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }

                val navigationBarStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }

                enableEdgeToEdge(
                    statusBarStyle = statusBarStyle,
                    navigationBarStyle = navigationBarStyle
                )

                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !isDarkTheme
                    isAppearanceLightNavigationBars = !isDarkTheme
                }

                onDispose { }
            }

            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    val apps = PackageManagerHelper.getInstalledApps(applicationContext, appContainer.appIconCache)
                    withContext(Dispatchers.Main) {
                        installedApps = apps
                    }
                }
                weatherService.updateLocationAndWeather(applicationContext)
            }

            DisposableEffect(Unit) {
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        scope.launch(Dispatchers.IO) {
                            val apps = PackageManagerHelper.getInstalledApps(applicationContext, appContainer.appIconCache)
                            withContext(Dispatchers.Main) {
                                installedApps = apps
                            }
                        }
                    }
                }
                val filter = IntentFilter().apply {
                    addAction(Intent.ACTION_PACKAGE_ADDED)
                    addAction(Intent.ACTION_PACKAGE_REMOVED)
                    addAction(Intent.ACTION_PACKAGE_CHANGED)
                    addDataScheme("package")
                }
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
                } else {
                    registerReceiver(receiver, filter)
                }

                onDispose {
                    unregisterReceiver(receiver)
                }
            }

            DisposableEffect(themeSettings.isAutoTheme, themeSettings.wallpaperUri) {
                val wallpaperReceiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        if (themeSettings.isAutoTheme && themeSettings.wallpaperUri.equals("system", ignoreCase = true)) {
                            scope.launch {
                                repository.extractAndApplyColorsFromWallpaper("system")
                            }
                        }
                    }
                }

                val filter = IntentFilter(Intent.ACTION_WALLPAPER_CHANGED)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    registerReceiver(wallpaperReceiver, filter, Context.RECEIVER_EXPORTED)
                } else {
                    registerReceiver(wallpaperReceiver, filter)
                }

                var colorListener: WallpaperManager.OnColorsChangedListener? = null
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    try {
                        val wm = WallpaperManager.getInstance(applicationContext)
                        colorListener = WallpaperManager.OnColorsChangedListener { _, which ->
                            if ((which and WallpaperManager.FLAG_SYSTEM) != 0) {
                                if (themeSettings.isAutoTheme && themeSettings.wallpaperUri.equals("system", ignoreCase = true)) {
                                    scope.launch {
                                        repository.extractAndApplyColorsFromWallpaper("system")
                                    }
                                }
                            }
                        }
                        wm.addOnColorsChangedListener(colorListener, Handler(Looper.getMainLooper()))
                    } catch (e: Exception) {
                        colorListener = null
                    }
                }

                onDispose {
                    try {
                        unregisterReceiver(wallpaperReceiver)
                    } catch (e: Exception) { }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1 && colorListener != null) {
                        try {
                            val wm = WallpaperManager.getInstance(applicationContext)
                            wm.removeOnColorsChangedListener(colorListener)
                        } catch (e: Exception) { }
                    }
                }
            }

            BackHandler(enabled = currentScreen != SCREEN_HOME) {
                currentScreen = SCREEN_HOME
            }

            GabutLauncherTheme(customColors = customColors) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent
                ) {
                    when (currentScreen) {
                        SCREEN_LOCK -> {
                            LockScreenView(
                                wallpaperUri = themeSettings.wallpaperUri,
                                topPadding = statusBarTopDp,
                                onUnlock = { currentScreen = SCREEN_HOME }
                            )
                        }

                        SCREEN_HOME, SCREEN_APPDRAWER -> {
                            HomeAppDrawerContainer(
                                wallpaperUri = themeSettings.wallpaperUri,
                                topPadding = statusBarTopDp,
                                bottomPadding = navBarBottomDp,
                                installedApps = installedApps,
                                favoritePackageNames = favorites,
                                recentPackageNames = recents,
                                widgetsList = widgetsList,
                                onSaveWidgets = { list ->
                                    scope.launch { repository.saveWidgets(list) }
                                },
                                isAppDrawerRequested = currentScreen == SCREEN_APPDRAWER,
                                onOpenSettings = { currentScreen = SCREEN_SETTINGS },
                                onLaunchApp = { pkg ->
                                    PackageManagerHelper.launchApp(this@MainActivity, pkg)
                                    scope.launch { repository.addRecentApp(pkg) }
                                },
                                onToggleFavorite = { pkg ->
                                    scope.launch {
                                        if (favorites.contains(pkg)) {
                                            repository.removeFavorite(pkg)
                                        } else {
                                            repository.addFavorite(pkg)
                                        }
                                    }
                                },
                                onCleanMemory = {
                                    PackageManagerHelper.cleanLauncherMemory(this@MainActivity)
                                },
                                onLockScreenShortcut = {
                                    lockScreenOrSimulate {
                                        currentScreen = SCREEN_LOCK
                                    }
                                },
                                weatherService = weatherService,
                                onAppDrawerStateChanged = { isOpen ->
                                    currentScreen = if (isOpen) SCREEN_APPDRAWER else SCREEN_HOME
                                }
                            )
                        }

                        SCREEN_SETTINGS -> {
                            SettingsView(
                                wallpaperUri = themeSettings.wallpaperUri,
                                topPadding = statusBarTopDp,
                                bottomPadding = navBarBottomDp,
                                themeSettings = themeSettings,
                                onUpdateAutoTheme = { enabled ->
                                    scope.launch { repository.setAutoTheme(enabled) }
                                },
                                onUpdateColors = { mainBg, secBg, glass, violet, blue, cyan ->
                                    scope.launch {
                                        repository.updateColors(mainBg, secBg, glass, violet, blue, cyan)
                                    }
                                },
                                onExtractColorsFromWallpaper = { uri ->
                                    scope.launch { repository.extractAndApplyColorsFromWallpaper(uri) }
                                },
                                onSetWallpaperUri = { uri ->
                                    scope.launch { repository.setWallpaperUri(uri) }
                                },
                                onRemoveWallpaper = {
                                    scope.launch { repository.removeWallpaper() }
                                },
                                onResetDefaultTheme = {
                                    scope.launch { repository.resetThemeToDefault() }
                                },
                                onBack = { currentScreen = SCREEN_HOME }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun lockScreenOrSimulate(onSimulate: () -> Unit) {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        val comp = ComponentName(this, LauncherAdminReceiver::class.java)

        if (dpm != null && dpm.isAdminActive(comp)) {
            try {
                dpm.lockNow()
            } catch (e: Exception) {
                onSimulate()
            }
        } else {
            try {
                val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                    putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, comp)
                    putExtra(
                        DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                        "Aktifkan izin ini untuk mengunci layar menggunakan shortcut Kunci Layar."
                    )
                }
                startActivity(intent)
            } catch (e: Exception) {
                onSimulate()
            }
        }
    }
}
