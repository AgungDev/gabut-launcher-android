package com.ganz.launcher

import android.annotation.SuppressLint
import android.app.Activity
import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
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
import com.ganz.launcher.core.platform.AppWidgetHostManager
import com.ganz.launcher.core.platform.InstalledWidgetOption
import com.ganz.launcher.core.platform.LockScreenScheduler
import com.ganz.launcher.core.platform.PackageManagerHelper
import com.ganz.launcher.core.platform.PinnedFavorites
import com.ganz.launcher.data.LauncherThemeSettings
import com.ganz.launcher.data.repository.LauncherRepository
import com.ganz.launcher.feature.home.HomeAppDrawerContainer
import com.ganz.launcher.feature.home.HomeWorkspaceMutations
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem
import com.ganz.launcher.feature.home.widgets.lockscreen.AccessibilityDisclosureDialog
import com.ganz.launcher.feature.lockscreen.LockScreenView
import com.ganz.launcher.feature.settings.SettingsView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    companion object {
        const val SCREEN_LOCK = 0
        const val SCREEN_HOME = 1
        const val SCREEN_APPDRAWER = 2
        const val SCREEN_SETTINGS = 3
    }

    private data class PendingWidgetRequest(
        val appWidgetId: Int,
        val option: InstalledWidgetOption,
        val targetPageIndex: Int
    )

    private lateinit var repository: LauncherRepository
    private lateinit var appWidgetHostManager: AppWidgetHostManager
    private lateinit var lockScreenScheduler: LockScreenScheduler
    private val currentScreenState = mutableIntStateOf(SCREEN_HOME)
    private val isDeviceAdminActiveState = mutableStateOf(false)
    private val showAccessibilityDisclosureState = mutableStateOf(false)
    private val clearFocusSignalState = mutableIntStateOf(0)
    private var pendingWidgetRequest: PendingWidgetRequest? = null
    private var pendingLockSchedule: Pair<Int, Int>? = null
    private var pendingImmediateLock: Boolean = false

    private val lockPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        handleLockPermissionReturn()
    }

    private fun handleLockPermissionReturn() {
        if (!::lockScreenScheduler.isInitialized) return
        val active = lockScreenScheduler.isLockPermissionGranted()
        isDeviceAdminActiveState.value = active
        val pendingTime = pendingLockSchedule
        val immediate = pendingImmediateLock
        pendingLockSchedule = null
        pendingImmediateLock = false

        if (active) {
            if (pendingTime != null) {
                lockScreenScheduler.scheduleLockAt(pendingTime.first, pendingTime.second)
                Toast.makeText(
                    this,
                    String.format(java.util.Locale.US, "Kunci layar dijadwalkan pukul %02d:%02d", pendingTime.first, pendingTime.second),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (immediate) {
                lockScreenScheduler.lockScreenNow()
            }
        } else if (pendingTime != null || immediate) {
            Toast.makeText(
                this,
                "Aktifkan 'GABUT Auto Kunci Layar' di Aksesibilitas agar kunci layar berjalan tanpa meminta sandi ulang",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun requestLockPermission() {
        if (!lockScreenScheduler.isSupportedOnDevice()) {
            pendingLockSchedule = null
            pendingImmediateLock = false
            Toast.makeText(
                this,
                "Fitur Kunci Layar memerlukan minimal Android 9",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        showAccessibilityDisclosureState.value = true
    }

    private fun proceedToAccessibilitySettings() {
        showAccessibilityDisclosureState.value = false
        Toast.makeText(
            this,
            "Aktifkan 'GABUT Auto Kunci Layar' di menu Aksesibilitas",
            Toast.LENGTH_LONG
        ).show()
        lockPermissionLauncher.launch(lockScreenScheduler.createEnableLockPermissionIntent())
    }

    private fun declineAccessibilityDisclosure() {
        showAccessibilityDisclosureState.value = false
        pendingLockSchedule = null
        pendingImmediateLock = false
    }

    private val bindWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val pending = pendingWidgetRequest ?: return@registerForActivityResult
        if (result.resultCode == Activity.RESULT_OK) {
            completeOrConfigurePendingWidget(pending)
        } else {
            appWidgetHostManager.deleteAppWidgetId(pending.appWidgetId)
            pendingWidgetRequest = null
        }
    }

    override fun onStart() {
        super.onStart()
        if (::appWidgetHostManager.isInitialized) {
            appWidgetHostManager.startListening()
        }
    }

    private fun hideSoftKeyboard() {
        currentFocus?.clearFocus()
        WindowCompat.getInsetsController(window, window.decorView)
            .hide(WindowInsetsCompat.Type.ime())
        window.decorView.post {
            currentFocus?.clearFocus()
            WindowCompat.getInsetsController(window, window.decorView)
                .hide(WindowInsetsCompat.Type.ime())
        }
        clearFocusSignalState.intValue++
    }

    override fun onResume() {
        super.onResume()
        if (::lockScreenScheduler.isInitialized) {
            isDeviceAdminActiveState.value = lockScreenScheduler.isLockPermissionGranted()
            lockScreenScheduler.refreshState()
        }
        // Never pop up the soft keyboard when returning from another app
        hideSoftKeyboard()
    }

    override fun onStop() {
        super.onStop()
        if (::appWidgetHostManager.isInitialized) {
            appWidgetHostManager.stopListening()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        currentScreenState.intValue = SCREEN_HOME
        hideSoftKeyboard()
    }

    @Deprecated("Required by AppWidgetHost.startAppWidgetConfigureActivityForResult")
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == AppWidgetHostManager.REQUEST_CONFIGURE_APPWIDGET) {
            val pending = pendingWidgetRequest ?: return
            pendingWidgetRequest = null
            if (resultCode == Activity.RESULT_OK) {
                persistAddedWidget(pending)
            } else {
                appWidgetHostManager.deleteAppWidgetId(pending.appWidgetId)
            }
        }
    }

    private fun startAddAppWidgetFlow(option: InstalledWidgetOption, targetPageIndex: Int) {
        val appWidgetId = appWidgetHostManager.allocateAppWidgetId()
        val pending = PendingWidgetRequest(
            appWidgetId = appWidgetId,
            option = option,
            targetPageIndex = targetPageIndex
        )
        pendingWidgetRequest = pending

        val allowed = appWidgetHostManager.bindAppWidgetIdIfAllowed(appWidgetId, option.providerInfo)
        if (allowed) {
            completeOrConfigurePendingWidget(pending)
        } else {
            try {
                bindWidgetLauncher.launch(
                    appWidgetHostManager.createBindIntent(appWidgetId, option.providerInfo)
                )
            } catch (e: Exception) {
                appWidgetHostManager.deleteAppWidgetId(appWidgetId)
                pendingWidgetRequest = null
                Toast.makeText(this, "Gagal meminta izin widget", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun completeOrConfigurePendingWidget(pending: PendingWidgetRequest) {
        if (appWidgetHostManager.requiresConfiguration(pending.option.providerInfo)) {
            val launched = appWidgetHostManager.startConfigureActivity(this, pending.appWidgetId)
            if (!launched) {
                pendingWidgetRequest = null
                persistAddedWidget(pending)
            }
        } else {
            pendingWidgetRequest = null
            persistAddedWidget(pending)
        }
    }

    private fun persistAddedWidget(pending: PendingWidgetRequest) {
        lifecycleScope.launch {
            val currentItems = repository.homeItemsFlow.first()
            val updated = HomeWorkspaceMutations.addAppWidget(
                currentItems = currentItems,
                appWidgetId = pending.appWidgetId,
                componentName = pending.option.componentName,
                widgetLabel = pending.option.widgetLabel,
                colSpan = pending.option.suggestedColSpan,
                rowSpan = pending.option.suggestedRowSpan,
                pageIndex = pending.targetPageIndex
            )
            repository.saveHomeItems(updated)
        }
    }

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()

        val appContainer = com.ganz.launcher.di.AppContainerProvider.getContainer(applicationContext)
        repository = appContainer.repository
        appWidgetHostManager = appContainer.appWidgetHostManager
        lockScreenScheduler = appContainer.lockScreenScheduler
        isDeviceAdminActiveState.value = lockScreenScheduler.isLockPermissionGranted()
        appWidgetHostManager.startListening()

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
            val isDeviceAdminActive by remember { isDeviceAdminActiveState }
            val showAccessibilityDisclosure by remember { showAccessibilityDisclosureState }
            val clearFocusSignal by remember { clearFocusSignalState }
            val focusManager = LocalFocusManager.current
            val keyboardController = LocalSoftwareKeyboardController.current
            var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }

            LaunchedEffect(clearFocusSignal, currentScreen) {
                if (currentScreen == SCREEN_HOME || clearFocusSignal > 0) {
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()
                }
            }

            val themeSettings by repository.themeSettingsFlow.collectAsStateWithLifecycle(initialValue = LauncherThemeSettings())
            val favorites by repository.favoritesFlow.collectAsStateWithLifecycle(initialValue = emptySet())
            val effectiveFavorites = remember(favorites, installedApps) {
                PinnedFavorites.mergeFavoritePackages(favorites, installedApps)
            }
            val recents by repository.recentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
            val homeItems by repository.homeItemsFlow.collectAsStateWithLifecycle(initialValue = emptyList<HomeWorkspaceItem>())
            val lockScheduleState by lockScreenScheduler.scheduleState.collectAsStateWithLifecycle()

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
                    repository.seedDefaultGameFolderIfNeeded(apps)
                    withContext(Dispatchers.Main) {
                        installedApps = apps
                    }
                }
            }

            DisposableEffect(Unit) {
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        scope.launch(Dispatchers.IO) {
                            val apps = PackageManagerHelper.getInstalledApps(applicationContext, appContainer.appIconCache)
                            if (
                                intent?.action == Intent.ACTION_PACKAGE_ADDED &&
                                !intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
                            ) {
                                val addedPkg = intent.data?.schemeSpecificPart.orEmpty()
                                repository.syncNewGameToDefaultFolderIfPresent(addedPkg, apps)
                            }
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
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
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
                                favoritePackageNames = effectiveFavorites,
                                recentPackageNames = recents,
                                homeItems = homeItems,
                                lockScheduleState = lockScheduleState,
                                isDeviceAdminActive = isDeviceAdminActive,
                                appWidgetHostManager = appWidgetHostManager,
                                appIconCache = appContainer.appIconCache,
                                onSaveHomeItems = { updatedItems ->
                                    scope.launch { repository.saveHomeItems(updatedItems) }
                                },
                                onRequestAddAppWidget = { option, targetPage ->
                                    startAddAppWidgetFlow(option, targetPage)
                                },
                                onRequestDeviceAdmin = {
                                    pendingLockSchedule = null
                                    pendingImmediateLock = false
                                    requestLockPermission()
                                },
                                onScheduleLock = { hour, minute ->
                                    if (!lockScreenScheduler.isSupportedOnDevice()) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Fitur Kunci Layar memerlukan minimal Android 9",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else if (lockScreenScheduler.isLockPermissionGranted()) {
                                        lockScreenScheduler.scheduleLockAt(hour, minute)
                                    } else {
                                        pendingLockSchedule = hour to minute
                                        pendingImmediateLock = false
                                        requestLockPermission()
                                    }
                                },
                                onCancelLockSchedule = {
                                    lockScreenScheduler.cancelSchedule()
                                },
                                onLockNow = {
                                    if (!lockScreenScheduler.isSupportedOnDevice()) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Fitur Kunci Layar memerlukan minimal Android 9",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else if (!lockScreenScheduler.lockScreenNow()) {
                                        pendingLockSchedule = null
                                        pendingImmediateLock = true
                                        requestLockPermission()
                                    }
                                },
                                onLockCountdownExpired = {
                                    lockScreenScheduler.triggerScheduledLockIfDue()
                                },
                                onAddAppToHomeFromDrawer = { pkg ->
                                    scope.launch {
                                        val updated = HomeWorkspaceMutations.addAppsToPage(
                                            currentItems = homeItems,
                                            packages = listOf(pkg),
                                            pageIndex = 0
                                        )
                                        repository.saveHomeItems(updated)
                                    }
                                },
                                isAppDrawerRequested = currentScreen == SCREEN_APPDRAWER,
                                onOpenSettings = {
                                    focusManager.clearFocus(force = true)
                                    keyboardController?.hide()
                                    currentScreen = SCREEN_SETTINGS
                                },
                                onLaunchApp = { pkg ->
                                    focusManager.clearFocus(force = true)
                                    keyboardController?.hide()
                                    hideSoftKeyboard()
                                    PackageManagerHelper.launchApp(this@MainActivity, pkg)
                                    scope.launch { repository.addRecentApp(pkg) }
                                },
                                onToggleFavorite = { pkg ->
                                    if (PinnedFavorites.isPinnedPackage(pkg)) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Aplikasi ini tersemat tetap di favorit",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        scope.launch {
                                            if (favorites.contains(pkg)) {
                                                repository.removeFavorite(pkg)
                                            } else {
                                                repository.addFavorite(pkg)
                                            }
                                        }
                                    }
                                },
                                onSetFavorites = { pkgs ->
                                    val merged = PinnedFavorites.mergeFavoritePackages(pkgs, installedApps)
                                    scope.launch { repository.setFavorites(merged) }
                                },
                                onRemoveFavorite = { pkg ->
                                    if (PinnedFavorites.isPinnedPackage(pkg)) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Aplikasi ini tersemat tetap di favorit",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        scope.launch { repository.removeFavorite(pkg) }
                                    }
                                },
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

                    if (showAccessibilityDisclosure) {
                        AccessibilityDisclosureDialog(
                            onAccept = { proceedToAccessibilitySettings() },
                            onDecline = { declineAccessibilityDisclosure() }
                        )
                    }
                }
            }
        }
    }
}
