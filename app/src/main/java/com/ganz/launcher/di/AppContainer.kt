package com.ganz.launcher.di

import android.content.Context
import com.ganz.launcher.core.platform.AppIconCache
import com.ganz.launcher.core.platform.AppWidgetHostManager
import com.ganz.launcher.core.platform.LockScreenScheduler
import com.ganz.launcher.data.db.LauncherDatabase
import com.ganz.launcher.data.repository.LauncherRepository
import com.ganz.launcher.feature.weather.WeatherService

interface AppContainer {
    val applicationContext: Context
    val database: LauncherDatabase
    val repository: LauncherRepository
    val weatherService: WeatherService
    val appIconCache: AppIconCache
    val appWidgetHostManager: AppWidgetHostManager
    val lockScreenScheduler: LockScreenScheduler
}

object AppContainerProvider {
    @Volatile
    private var container: AppContainer? = null

    fun setContainer(appContainer: AppContainer) {
        container = appContainer
    }

    fun getContainer(context: Context): AppContainer {
        return container ?: synchronized(this) {
            val c = container ?: DefaultAppContainer(context.applicationContext)
            container = c
            c
        }
    }
}
