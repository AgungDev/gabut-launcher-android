package com.ganz.launcher.core.platform

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.SizeF
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.ViewGroup
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.ceil

class LauncherAppWidgetHostView(context: Context) : AppWidgetHostView(context) {
    @Volatile
    var interceptTouchesForEditMode: Boolean = false

    var onWidgetDragStart: (() -> Unit)? = null
    var onWidgetDragDelta: ((dx: Float, dy: Float) -> Unit)? = null
    var onWidgetDragEnd: ((didMove: Boolean) -> Unit)? = null

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong().coerceAtMost(420L)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var downRawX = 0f
    private var downRawY = 0f
    private var lastRawX = 0f
    private var lastRawY = 0f
    private var isLongPressActive = false
    private var hasDragged = false

    private val longPressRunnable = Runnable {
        isLongPressActive = true
        hasDragged = false
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        parent?.requestDisallowInterceptTouchEvent(true)
        onWidgetDragStart?.invoke()
    }

    private fun cancelLongPressTimer() {
        mainHandler.removeCallbacks(longPressRunnable)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        if (interceptTouchesForEditMode) {
            cancelLongPressTimer()
            isLongPressActive = false
            return true
        }
        val event = ev ?: return super.onInterceptTouchEvent(null)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downRawX = event.rawX
                downRawY = event.rawY
                lastRawX = event.rawX
                lastRawY = event.rawY
                isLongPressActive = false
                hasDragged = false
                cancelLongPressTimer()
                if (onWidgetDragStart != null) {
                    mainHandler.postDelayed(longPressRunnable, longPressTimeout)
                }
            }

            MotionEvent.ACTION_MOVE -> {
                if (isLongPressActive) {
                    return true
                }
                if (abs(event.rawX - downRawX) > touchSlop || abs(event.rawY - downRawY) > touchSlop) {
                    cancelLongPressTimer()
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                cancelLongPressTimer()
                if (isLongPressActive) {
                    val moved = hasDragged
                    isLongPressActive = false
                    hasDragged = false
                    parent?.requestDisallowInterceptTouchEvent(false)
                    onWidgetDragEnd?.invoke(moved)
                    return true
                }
            }
        }
        return isLongPressActive || super.onInterceptTouchEvent(event)
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (interceptTouchesForEditMode) {
            return false
        }
        val ev = event ?: return super.onTouchEvent(null)
        if (!isLongPressActive) {
            return super.onTouchEvent(ev)
        }
        when (ev.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.rawX - lastRawX
                val dy = ev.rawY - lastRawY
                lastRawX = ev.rawX
                lastRawY = ev.rawY
                if (!hasDragged && (abs(ev.rawX - downRawX) > touchSlop || abs(ev.rawY - downRawY) > touchSlop)) {
                    hasDragged = true
                }
                if (hasDragged) {
                    onWidgetDragDelta?.invoke(dx, dy)
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val moved = hasDragged
                isLongPressActive = false
                hasDragged = false
                cancelLongPressTimer()
                parent?.requestDisallowInterceptTouchEvent(false)
                if (ev.actionMasked == MotionEvent.ACTION_UP && !moved) {
                    performClick()
                }
                onWidgetDragEnd?.invoke(moved)
                return true
            }
        }
        return true
    }
}

class LauncherAppWidgetHost(context: Context, hostId: Int) : AppWidgetHost(context, hostId) {
    override fun onCreateView(
        context: Context,
        appWidgetId: Int,
        appWidget: AppWidgetProviderInfo?
    ): AppWidgetHostView {
        return LauncherAppWidgetHostView(context)
    }
}

@Immutable
data class InstalledWidgetOption(
    val providerInfo: AppWidgetProviderInfo,
    val componentName: String,
    val packageName: String,
    val appLabel: String,
    val widgetLabel: String,
    val suggestedColSpan: Int,
    val suggestedRowSpan: Int,
    val previewBitmap: ImageBitmap? = null
)

@Immutable
data class InstalledAppWidgetGroup(
    val packageName: String,
    val appLabel: String,
    val appIcon: ImageBitmap? = null,
    val widgets: List<InstalledWidgetOption>
)

class AppWidgetHostManager(private val appContext: Context) {

    companion object {
        private const val TAG = "AppWidgetHostManager"
        const val APPWIDGET_HOST_ID = 1024
        const val REQUEST_CONFIGURE_APPWIDGET = 9002
    }

    val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(appContext)
    val appWidgetHost: LauncherAppWidgetHost = LauncherAppWidgetHost(appContext, APPWIDGET_HOST_ID)

    private val hostViewCache = ConcurrentHashMap<Int, LauncherAppWidgetHostView>()
    private var isListening = false

    fun startListening() {
        if (isListening) return
        try {
            appWidgetHost.startListening()
            isListening = true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start AppWidgetHost listening", e)
        }
    }

    fun stopListening() {
        if (!isListening) return
        try {
            appWidgetHost.stopListening()
            isListening = false
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop AppWidgetHost listening", e)
        }
    }

    fun allocateAppWidgetId(): Int = appWidgetHost.allocateAppWidgetId()

    fun deleteAppWidgetId(appWidgetId: Int) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        hostViewCache.remove(appWidgetId)?.let { view ->
            (view.parent as? ViewGroup)?.removeView(view)
        }
        try {
            appWidgetHost.deleteAppWidgetId(appWidgetId)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete appWidgetId=$appWidgetId", e)
        }
    }

    fun bindAppWidgetIdIfAllowed(appWidgetId: Int, providerInfo: AppWidgetProviderInfo): Boolean {
        return try {
            appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, providerInfo.profile, providerInfo.provider, null)
        } catch (e: Exception) {
            try {
                appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, providerInfo.provider)
            } catch (e2: Exception) {
                Log.e(TAG, "bindAppWidgetIdIfAllowed failed", e2)
                false
            }
        }
    }

    fun createBindIntent(appWidgetId: Int, providerInfo: AppWidgetProviderInfo): Intent {
        return Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, providerInfo.provider)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, providerInfo.profile)
        }
    }

    fun requiresConfiguration(providerInfo: AppWidgetProviderInfo): Boolean {
        if (providerInfo.configure == null) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val optional = (providerInfo.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL) != 0
            if (optional) return false
        }
        return true
    }

    fun startConfigureActivity(activity: Activity, appWidgetId: Int): Boolean {
        return try {
            appWidgetHost.startAppWidgetConfigureActivityForResult(
                activity,
                appWidgetId,
                0,
                REQUEST_CONFIGURE_APPWIDGET,
                null
            )
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch widget configure activity", e)
            false
        }
    }

    fun getProviderInfo(appWidgetId: Int, fallbackComponent: String = ""): AppWidgetProviderInfo? {
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            appWidgetManager.getAppWidgetInfo(appWidgetId)?.let { return it }
        }
        if (fallbackComponent.isNotBlank()) {
            val cn = ComponentName.unflattenFromString(fallbackComponent)
            if (cn != null) {
                return appWidgetManager.installedProviders.firstOrNull { it.provider == cn }
            }
        }
        return null
    }

    fun getOrCreateHostView(
        context: Context,
        appWidgetId: Int,
        providerInfo: AppWidgetProviderInfo
    ): LauncherAppWidgetHostView {
        val existing = hostViewCache[appWidgetId]
        if (existing != null) {
            (existing.parent as? ViewGroup)?.removeView(existing)
            return existing
        }

        val created = appWidgetHost.createView(
            context.applicationContext,
            appWidgetId,
            providerInfo
        ) as LauncherAppWidgetHostView
        created.setAppWidget(appWidgetId, providerInfo)
        hostViewCache[appWidgetId] = created
        return created
    }

    fun updateWidgetSize(
        hostView: AppWidgetHostView,
        widthDp: Int,
        heightDp: Int
    ) {
        val safeW = widthDp.coerceAtLeast(48)
        val safeH = heightDp.coerceAtLeast(48)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                hostView.updateAppWidgetSize(
                    Bundle(),
                    listOf(SizeF(safeW.toFloat(), safeH.toFloat()))
                )
            } else {
                @Suppress("DEPRECATION")
                hostView.updateAppWidgetSize(null, safeW, safeH, safeW, safeH)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed updating widget size to ${safeW}x${safeH}dp", e)
        }
    }

    fun computeDefaultSpan(info: AppWidgetProviderInfo, maxColumns: Int = 4): Pair<Int, Int> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (info.targetCellWidth > 0 && info.targetCellHeight > 0) {
                return info.targetCellWidth.coerceIn(1, maxColumns) to
                    info.targetCellHeight.coerceIn(1, 4)
            }
        }
        val density = appContext.resources.displayMetrics.density.coerceAtLeast(1f)
        val minWidthDp = info.minWidth / density
        val minHeightDp = info.minHeight / density
        val cols = ceil((minWidthDp + 30.0) / 70.0).toInt().coerceIn(1, maxColumns)
        val rows = ceil((minHeightDp + 30.0) / 70.0).toInt().coerceIn(1, 4)
        return cols to rows
    }

    fun loadInstalledWidgetGroups(
        iconCache: AppIconCache,
        maxColumns: Int = 4
    ): List<InstalledAppWidgetGroup> {
        val pm = appContext.packageManager
        val providers = try {
            appWidgetManager.installedProviders ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error loading installed widget providers", e)
            emptyList()
        }

        val grouped = LinkedHashMap<String, MutableList<InstalledWidgetOption>>()
        val appLabels = HashMap<String, String>()

        for (info in providers) {
            val pkg = info.provider.packageName
            val appLabel = appLabels.getOrPut(pkg) {
                try {
                    val appInfo = pm.getApplicationInfo(pkg, 0)
                    pm.getApplicationLabel(appInfo).toString()
                } catch (e: Exception) {
                    pkg
                }
            }

            val widgetLabel = try {
                info.loadLabel(pm).orEmpty().ifBlank { appLabel }
            } catch (e: Exception) {
                appLabel
            }

            val (cols, rows) = computeDefaultSpan(info, maxColumns)

            val previewBitmap = try {
                val drawable = info.loadPreviewImage(appContext, 0)
                    ?: info.loadIcon(appContext, 0)
                drawable?.let {
                    val targetW = it.intrinsicWidth.takeIf { w -> w > 0 }?.coerceAtMost(320) ?: 160
                    val targetH = it.intrinsicHeight.takeIf { h -> h > 0 }?.coerceAtMost(200) ?: 120
                    it.toBitmap(width = targetW, height = targetH, config = Bitmap.Config.ARGB_8888)
                        .asImageBitmap()
                }
            } catch (e: Exception) {
                null
            }

            val option = InstalledWidgetOption(
                providerInfo = info,
                componentName = info.provider.flattenToString(),
                packageName = pkg,
                appLabel = appLabel,
                widgetLabel = widgetLabel,
                suggestedColSpan = cols,
                suggestedRowSpan = rows,
                previewBitmap = previewBitmap
            )
            grouped.getOrPut(pkg) { mutableListOf() }.add(option)
        }

        return grouped.map { (pkg, options) ->
            val appIcon = iconCache.getOrLoadIcon(appContext, pkg) {
                try {
                    pm.getApplicationIcon(pkg)
                } catch (e: Exception) {
                    pm.defaultActivityIcon
                }
            }
            InstalledAppWidgetGroup(
                packageName = pkg,
                appLabel = appLabels[pkg] ?: pkg,
                appIcon = appIcon,
                widgets = options.sortedBy { it.widgetLabel.lowercase(Locale.ROOT) }
            )
        }.sortedBy { it.appLabel.lowercase(Locale.ROOT) }
    }
}
