package com.ganz.launcher.core.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import com.ganz.launcher.feature.home.widgets.lockscreen.LockScheduleCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class LockScheduleState(
    val isScheduled: Boolean = false,
    val targetEpochMillis: Long = 0L,
    val targetHour: Int = 0,
    val targetMinute: Int = 0,
    val totalDurationMillis: Long = 0L,
    val isTomorrow: Boolean = false
)

/**
 * Coordinates biometric-friendly screen locking (Accessibility GLOBAL_ACTION_LOCK_SCREEN on Android 9+,
 * Device Admin fallback on Android 7-8), persistent Auto-Lock schedule storage,
 * and AlarmManager background execution for GABUT Launcher.
 */
class LockScreenScheduler(context: Context) {

    companion object {
        private const val PREFS_NAME = "gabut_lock_schedule_prefs"
        private const val KEY_TARGET_MILLIS = "target_epoch_millis"
        private const val KEY_TARGET_HOUR = "target_hour"
        private const val KEY_TARGET_MINUTE = "target_minute"
        private const val KEY_TOTAL_DURATION = "total_duration_millis"
        private const val KEY_IS_TOMORROW = "is_tomorrow"
        private const val ALARM_REQUEST_CODE = 90421
    }

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val devicePolicyManager =
        appContext.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val alarmManager =
        appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val adminComponent = ComponentName(appContext, LauncherAdminReceiver::class.java)
    private val accessibilityComponent = ComponentName(appContext, LockScreenAccessibilityService::class.java)

    private val _scheduleState = MutableStateFlow(loadPersistedState())
    val scheduleState: StateFlow<LockScheduleState> = _scheduleState.asStateFlow()

    fun usesAccessibilityLock(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

    fun isAccessibilityLockActive(): Boolean {
        if (LockScreenAccessibilityService.isRunning()) return true
        return try {
            val enabledServices = Settings.Secure.getString(
                appContext.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            val fullName = accessibilityComponent.flattenToString()
            val shortName = accessibilityComponent.flattenToShortString()
            enabledServices.split(':').any { entry ->
                entry.equals(fullName, ignoreCase = true) ||
                    entry.equals(shortName, ignoreCase = true)
            }
        } catch (_: Exception) {
            false
        }
    }

    fun isDeviceAdminActive(): Boolean {
        return try {
            devicePolicyManager.isAdminActive(adminComponent)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * On Android 9+ (API 28+), checks Accessibility Service so locking preserves fingerprint/face unlock
     * without forcing the "Kata sandi layar kunci diperlukan" Device Admin prompt.
     * On Android 7-8 (API 24-27), falls back to Device Admin.
     */
    fun isLockPermissionGranted(): Boolean {
        return if (usesAccessibilityLock()) {
            isAccessibilityLockActive()
        } else {
            isDeviceAdminActive()
        }
    }

    fun createEnableLockPermissionIntent(): Intent {
        return if (usesAccessibilityLock()) {
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        } else {
            Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                putExtra(
                    DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "Izinkan GABUT Launcher mengunci dan mematikan layar otomatis sesuai jadwal waktu yang Anda atur."
                )
            }
        }
    }

    /**
     * Immediately turns off and locks the device screen.
     * Uses GLOBAL_ACTION_LOCK_SCREEN on Android 9+ so biometrics (fingerprint/face unlock) keep working.
     */
    fun lockScreenNow(): Boolean {
        if (usesAccessibilityLock()) {
            return LockScreenAccessibilityService.lockScreen()
        }
        if (!isDeviceAdminActive()) return false
        return try {
            devicePolicyManager.lockNow()
            true
        } catch (_: SecurityException) {
            false
        }
    }

    /**
     * Schedules an automatic screen lock at [targetHour]:[targetMinute].
     */
    fun scheduleLockAt(
        targetHour: Int,
        targetMinute: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): LockScheduleState {
        val computed = LockScheduleCalculator.computeNextTarget(
            targetHour = targetHour,
            targetMinute = targetMinute,
            nowMillis = nowMillis
        )

        val newState = LockScheduleState(
            isScheduled = true,
            targetEpochMillis = computed.targetEpochMillis,
            targetHour = computed.targetHour,
            targetMinute = computed.targetMinute,
            totalDurationMillis = computed.remainingMillis.coerceAtLeast(1000L),
            isTomorrow = computed.isTomorrow
        )

        persistState(newState)
        scheduleSystemAlarm(computed.targetEpochMillis)
        _scheduleState.value = newState
        return newState
    }

    /**
     * Cancels any active lock countdown and clears persisted state.
     */
    fun cancelSchedule() {
        cancelSystemAlarm()
        clearPersistedState()
        _scheduleState.value = LockScheduleState()
    }

    /**
     * Reloads persisted schedule state (e.g. after returning from background or AlarmReceiver).
     * Automatically clears expired schedules.
     */
    fun refreshState(nowMillis: Long = System.currentTimeMillis()) {
        val loaded = loadPersistedState(nowMillis)
        _scheduleState.value = loaded
    }

    /**
     * Called when countdown reaches zero while app is in foreground or via AlarmReceiver.
     */
    fun triggerScheduledLockIfDue(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val current = loadPersistedState(nowMillis = 0L)
        if (!current.isScheduled) return false
        if (nowMillis < current.targetEpochMillis - 1500L) return false

        cancelSchedule()
        return lockScreenNow()
    }

    private fun scheduleSystemAlarm(triggerAtMillis: Long) {
        val pendingIntent = buildAlarmPendingIntent()
        alarmManager.cancel(pendingIntent)

        val canUseExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            try {
                alarmManager.canScheduleExactAlarms()
            } catch (_: Exception) {
                false
            }

        try {
            if (canUseExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun cancelSystemAlarm() {
        try {
            alarmManager.cancel(buildAlarmPendingIntent())
        } catch (_: Exception) {
            // Ignore cancellation errors
        }
    }

    private fun buildAlarmPendingIntent(): PendingIntent {
        val intent = Intent(appContext, LockScreenAlarmReceiver::class.java).apply {
            action = LockScreenAlarmReceiver.ACTION_EXECUTE_SCHEDULED_LOCK
        }
        return PendingIntent.getBroadcast(
            appContext,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun persistState(state: LockScheduleState) {
        prefs.edit()
            .putLong(KEY_TARGET_MILLIS, state.targetEpochMillis)
            .putInt(KEY_TARGET_HOUR, state.targetHour)
            .putInt(KEY_TARGET_MINUTE, state.targetMinute)
            .putLong(KEY_TOTAL_DURATION, state.totalDurationMillis)
            .putBoolean(KEY_IS_TOMORROW, state.isTomorrow)
            .apply()
    }

    private fun clearPersistedState() {
        prefs.edit().clear().apply()
    }

    private fun loadPersistedState(nowMillis: Long = System.currentTimeMillis()): LockScheduleState {
        val targetMillis = prefs.getLong(KEY_TARGET_MILLIS, 0L)
        if (targetMillis <= 0L) return LockScheduleState()
        if (nowMillis > 0L && targetMillis <= nowMillis) {
            clearPersistedState()
            return LockScheduleState()
        }
        return LockScheduleState(
            isScheduled = true,
            targetEpochMillis = targetMillis,
            targetHour = prefs.getInt(KEY_TARGET_HOUR, 0),
            targetMinute = prefs.getInt(KEY_TARGET_MINUTE, 0),
            totalDurationMillis = prefs.getLong(KEY_TOTAL_DURATION, 1000L),
            isTomorrow = prefs.getBoolean(KEY_IS_TOMORROW, false)
        )
    }
}
