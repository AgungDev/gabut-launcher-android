package com.ganz.launcher.core.platform

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import java.lang.ref.WeakReference

/**
 * Lightweight AccessibilityService used exclusively on Android 9+ (API 28+)
 * to lock the screen via GLOBAL_ACTION_LOCK_SCREEN (identical to pressing the Power button),
 * preserving fingerprint and face unlock without triggering the Device Admin PIN/password prompt.
 */
class LockScreenAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        private var serviceRef: WeakReference<LockScreenAccessibilityService>? = null

        fun isRunning(): Boolean = serviceRef?.get() != null

        fun lockScreen(): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
            val service = serviceRef?.get() ?: return false
            return try {
                service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            } catch (_: Exception) {
                false
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceRef = WeakReference(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally empty: this service does not inspect screen content or user input.
    }

    override fun onInterrupt() {
        // No ongoing feedback to interrupt.
    }

    override fun onUnbind(intent: Intent?): Boolean {
        if (serviceRef?.get() === this) {
            serviceRef = null
        }
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        if (serviceRef?.get() === this) {
            serviceRef = null
        }
        super.onDestroy()
    }
}
