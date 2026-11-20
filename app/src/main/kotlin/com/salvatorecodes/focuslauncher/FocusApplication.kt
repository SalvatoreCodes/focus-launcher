package com.salvatorecodes.focuslauncher

import android.app.Application
import com.salvatorecodes.focuslauncher.data.AppRepository
import com.salvatorecodes.focuslauncher.data.SettingsRepository
import com.salvatorecodes.focuslauncher.data.UsageStatsRepository

class AppContainer(application: Application) {
    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(application)
    }
    val appRepository: AppRepository by lazy {
        AppRepository(application)
    }
    val usageStatsRepository: UsageStatsRepository by lazy {
        UsageStatsRepository(application)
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
