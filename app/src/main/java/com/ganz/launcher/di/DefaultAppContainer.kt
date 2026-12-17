package com.ganz.launcher.di

import android.content.Context
import com.ganz.launcher.core.platform.AppIconCache
import com.ganz.launcher.core.platform.AppWidgetHostManager
import com.ganz.launcher.core.platform.LockScreenScheduler
import com.ganz.launcher.data.db.LauncherDatabase
import com.ganz.launcher.data.repository.LauncherRepository
import com.ganz.launcher.data.repository.LauncherRepositoryImpl
import com.ganz.launcher.feature.weather.WeatherService

class DefaultAppContainer(override val applicationContext: Context) : AppContainer {

    override val database: LauncherDatabase by lazy {
        LauncherDatabase.getInstance(applicationContext)
    }

    override val repository: LauncherRepository by lazy {
        LauncherRepositoryImpl(applicationContext, database)
    }

    override val weatherService: WeatherService by lazy {
        WeatherService()
    }

    override val appIconCache: AppIconCache by lazy {
        AppIconCache()
    }

    override val appWidgetHostManager: AppWidgetHostManager by lazy {
        AppWidgetHostManager(applicationContext)
    }

    override val lockScreenScheduler: LockScreenScheduler by lazy {
        LockScreenScheduler(applicationContext)
    }
}
