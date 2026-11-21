package com.salvatorecodes.focuslauncher

import android.app.Application
import com.salvatorecodes.focuslauncher.data.AppRepository
import com.salvatorecodes.focuslauncher.data.FlashlightController
import com.salvatorecodes.focuslauncher.data.SettingsRepository
import com.salvatorecodes.focuslauncher.timer.AppTimerManager

class AppContainer(application: Application) {
    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(application)
    }
    val appRepository: AppRepository by lazy {
        AppRepository(application)
    }
    val flashlightController: FlashlightController by lazy {
        FlashlightController(application)
    }
    val appTimerManager: AppTimerManager by lazy {
        AppTimerManager(application)
    }
}

class FocusApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
