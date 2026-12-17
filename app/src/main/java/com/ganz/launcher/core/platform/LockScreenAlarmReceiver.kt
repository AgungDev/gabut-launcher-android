package com.ganz.launcher.core.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ganz.launcher.di.AppContainerProvider

/**
 * Receives the scheduled AlarmManager broadcast to automatically lock the screen
 * at the user-configured target time even if another app is in the foreground.
 */
class LockScreenAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_EXECUTE_SCHEDULED_LOCK = "com.ganz.launcher.action.EXECUTE_SCHEDULED_LOCK"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_EXECUTE_SCHEDULED_LOCK) return
        val scheduler = AppContainerProvider.getContainer(context.applicationContext).lockScreenScheduler
        scheduler.cancelSchedule()
        scheduler.lockScreenNow()
    }
}
