package com.ganz.launcher

import android.app.Application
import com.ganz.launcher.di.AppContainer
import com.ganz.launcher.di.AppContainerProvider
import com.ganz.launcher.di.DefaultAppContainer

class GabutApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        AppContainerProvider.setContainer(container)
    }
}
