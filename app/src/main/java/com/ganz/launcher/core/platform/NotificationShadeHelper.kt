package com.ganz.launcher.core.platform

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.lang.reflect.Method

object NotificationShadeHelper {

    private const val TAG = "NotificationShadeHelper"

    @SuppressLint("WrongConstant")
    fun expandNotificationShade(context: Context) {
        try {
            val statusBarService = context.getSystemService("statusbar")
            val statusBarManager = Class.forName("android.app.StatusBarManager")
            val method: Method = statusBarManager.getMethod("expandNotificationsPanel")
            method.isAccessible = true
            method.invoke(statusBarService)
        } catch (e: Exception) {
            try {
                val statusBarService = context.getSystemService("statusbar")
                val statusBarManager = Class.forName("android.app.StatusBarManager")
                val method = statusBarManager.getMethod("expand")
                method.isAccessible = true
                method.invoke(statusBarService)
            } catch (e2: Exception) {
                try {
                    val intent = Intent("android.intent.action.EXPAND_STATUS_BAR")
                    context.sendBroadcast(intent)
                } catch (e3: Exception) {
                    Log.e(TAG, "Failed to expand notification panel", e3)
                }
            }
        }
    }
}
