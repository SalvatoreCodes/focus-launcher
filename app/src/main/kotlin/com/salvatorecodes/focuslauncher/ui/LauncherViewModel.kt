package com.salvatorecodes.focuslauncher.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.salvatorecodes.focuslauncher.data.AppRepository
import com.salvatorecodes.focuslauncher.data.AppSearchFilter
import com.salvatorecodes.focuslauncher.data.SearchableItem
import com.salvatorecodes.focuslauncher.data.SettingsRepository
import com.salvatorecodes.focuslauncher.data.SystemActions
import com.salvatorecodes.focuslauncher.data.UsageStatsRepository
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.AppShortcutEntry
import com.salvatorecodes.focuslauncher.model.DailyUsageSummary
import com.salvatorecodes.focuslauncher.model.InstalledAppsState
import com.salvatorecodes.focuslauncher.model.LauncherSettings
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.model.TextScale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LauncherDestination {
    HOME,
    DRAWER,
    SETTINGS,
}

data class LauncherUiState(
    val destination: LauncherDestination = LauncherDestination.HOME,
    val settings: LauncherSettings = LauncherSettings(),
    val appsState: InstalledAppsState = InstalledAppsState(),
    val pinnedEntries: List<AppEntry> = emptyList(),
    val filteredRegularApps: List<AppEntry> = emptyList(),
    val filteredPrivateApps: List<AppEntry> = emptyList(),
    val searchQuery: String = "",
    val selectedAppForSheet: AppEntry? = null,
    val selectedAppShortcuts: List<AppShortcutEntry> = emptyList(),
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val batteryPercent: Int? = null,
    val usageSummary: DailyUsageSummary = DailyUsageSummary(),
    val isDefaultHome: Boolean = true,
    val defaultHomePromptDismissed: Boolean = false,
)

private data class TransientState(
    val destination: LauncherDestination = LauncherDestination.HOME,
    val settingsReturnDestination: LauncherDestination = LauncherDestination.HOME,
    val searchQuery: String = "",
    val selectedAppForSheet: AppEntry? = null,
    val selectedAppShortcuts: List<AppShortcutEntry> = emptyList(),
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val batteryPercent: Int? = null,
    val usageSummary: DailyUsageSummary = DailyUsageSummary(),
    val isDefaultHome: Boolean = true,
    val defaultHomePromptDismissed: Boolean = false,
)

class LauncherViewModel(
    private val appContext: Context,
    private val appRepository: AppRepository,
    private val settingsRepository: SettingsRepository,
    private val usageStatsRepository: UsageStatsRepository,
) : ViewModel() {

    private val transientState = MutableStateFlow(
        TransientState(isDefaultHome = SystemActions.isDefaultHomeLauncher(appContext)),
    )

    private var latestSettings: LauncherSettings = LauncherSettings()

    val uiState: StateFlow<LauncherUiState> = combine(
        transientState,
        settingsRepository.settingsFlow,
        appRepository.appsState,
    ) { transient, settings, appsState ->
        latestSettings = settings

        val appByKey = appsState.regularApps.associateBy { it.key }
        val pinnedEntries = settings.pinnedApps.mapNotNull { appByKey[it] }

        val filteredRegular = AppSearchFilter.filterAndRank(
            items = appsState.regularApps.map { SearchableItem(it, it.label) },
            rawQuery = transient.searchQuery,
        )

        val filteredPrivate = if (appsState.isPrivateSpaceLocked) {
            emptyList()
        } else {
            val trimmed = transient.searchQuery.trim()
            if (trimmed.isEmpty() || trimmed.equals("private space", ignoreCase = true)) {
                appsState.privateApps
            } else {
                AppSearchFilter.filterAndRank(
                    items = appsState.privateApps.map { SearchableItem(it, it.label) },
                    rawQuery = trimmed,
                )
            }
        }

        LauncherUiState(
            destination = transient.destination,
            settings = settings,
            appsState = appsState,
            pinnedEntries = pinnedEntries,
            filteredRegularApps = filteredRegular,
            filteredPrivateApps = filteredPrivate,
            searchQuery = transient.searchQuery,
            selectedAppForSheet = transient.selectedAppForSheet,
            selectedAppShortcuts = transient.selectedAppShortcuts,
            currentTimeMillis = transient.currentTimeMillis,
            batteryPercent = transient.batteryPercent,
            usageSummary = transient.usageSummary,
            isDefaultHome = transient.isDefaultHome,
            defaultHomePromptDismissed = transient.defaultHomePromptDismissed,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(
            isDefaultHome = transientState.value.isDefaultHome,
        ),
    )

    init {
        refreshSystemState()
    }

    fun openDrawer() {
        transientState.value = transientState.value.copy(
            destination = LauncherDestination.DRAWER,
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
        )
    }

    fun openSettings() {
        val current = transientState.value
        val returnTo = if (current.destination == LauncherDestination.SETTINGS) {
            current.settingsReturnDestination
        } else {
            current.destination
        }
        transientState.value = current.copy(
            destination = LauncherDestination.SETTINGS,
            settingsReturnDestination = returnTo,
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
        )
        refreshSystemState()
    }

    fun closeSettings() {
        val current = transientState.value
        transientState.value = current.copy(
            destination = current.settingsReturnDestination,
        )
    }

    fun returnHome() {
        transientState.value = transientState.value.copy(
            destination = LauncherDestination.HOME,
            settingsReturnDestination = LauncherDestination.HOME,
            searchQuery = "",
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
        )
    }

    fun onSearchQueryChange(newQuery: String) {
        val current = transientState.value
        val isTypingForward = newQuery.trim().length > current.searchQuery.trim().length
        if (latestSettings.autoLaunchSingleMatch &&
            isTypingForward &&
            newQuery.trim().length >= 2
        ) {
            val apps = appRepository.appsState.value
            val regularMatches = AppSearchFilter.filterAndRank(
                items = apps.regularApps.map { SearchableItem(it, it.label) },
                rawQuery = newQuery,
            )
            val privateMatches = if (apps.isPrivateSpaceLocked) {
                emptyList()
            } else {
                AppSearchFilter.filterAndRank(
                    items = apps.privateApps.map { SearchableItem(it, it.label) },
                    rawQuery = newQuery,
                )
            }
            if (regularMatches.size == 1 && privateMatches.isEmpty()) {
                if (appRepository.launchApp(regularMatches.first())) {
                    returnHome()
                    return
                }
            }
        }
        transientState.value = current.copy(searchQuery = newQuery)
    }

    fun launchTopSearchMatch() {
        val state = uiState.value
        val target = state.filteredRegularApps.firstOrNull()
            ?: if (!state.appsState.isPrivateSpaceLocked) state.filteredPrivateApps.firstOrNull() else null
        if (target != null && appRepository.launchApp(target)) {
            returnHome()
        }
    }

    fun launchApp(entry: AppEntry) {
        if (appRepository.launchApp(entry)) {
            returnHome()
        }
    }

    fun openAppMenu(entry: AppEntry) {
        transientState.value = transientState.value.copy(
            selectedAppForSheet = entry,
            selectedAppShortcuts = emptyList(),
        )
        viewModelScope.launch {
            val shortcuts = appRepository.loadShortcuts(entry)
            if (transientState.value.selectedAppForSheet?.key == entry.key) {
                transientState.value = transientState.value.copy(selectedAppShortcuts = shortcuts)
            }
        }
    }

    fun dismissAppMenu() {
        transientState.value = transientState.value.copy(
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
        )
    }

    fun launchShortcut(shortcut: AppShortcutEntry) {
        if (appRepository.startShortcut(shortcut)) {
            returnHome()
        }
    }

    fun openAppInfo(entry: AppEntry) {
        dismissAppMenu()
        appRepository.openAppInfo(entry)
    }

    fun uninstallApp(entry: AppEntry) {
        dismissAppMenu()
        appRepository.uninstallApp(entry)
    }

    fun togglePin(entry: AppEntry) {
        val isPinned = entry.key in latestSettings.pinnedApps
        viewModelScope.launch {
            if (isPinned) {
                settingsRepository.unpinApp(entry.key)
            } else {
                settingsRepository.pinApp(entry.key)
            }
        }
    }

    fun movePinnedApp(entry: AppEntry, delta: Int) {
        viewModelScope.launch {
            settingsRepository.movePinnedApp(entry.key, delta)
        }
    }

    fun toggleWorkProfilePause() {
        val apps = appRepository.appsState.value
        val handle = apps.workProfileHandle ?: return
        appRepository.setQuietModeEnabled(handle, !apps.isWorkProfilePaused)
    }

    fun togglePrivateSpaceLock() {
        val apps = appRepository.appsState.value
        val handle = apps.privateProfileHandle ?: return
        appRepository.setQuietModeEnabled(handle, !apps.isPrivateSpaceLocked)
    }

    fun dismissDefaultHomePrompt() {
        transientState.value = transientState.value.copy(defaultHomePromptDismissed = true)
    }

    fun updateTimeAndBattery(timeMillis: Long, batteryPercent: Int?) {
        transientState.value = transientState.value.copy(
            currentTimeMillis = timeMillis,
            batteryPercent = batteryPercent ?: transientState.value.batteryPercent,
        )
    }

    fun refreshSystemState() {
        val isDefault = SystemActions.isDefaultHomeLauncher(appContext)
        transientState.value = transientState.value.copy(
            currentTimeMillis = System.currentTimeMillis(),
            isDefaultHome = isDefault,
        )
        viewModelScope.launch {
            val showUsage = settingsRepository.settingsFlow.first().showUsageStats
            if (showUsage) {
                val summary = usageStatsRepository.loadTodaySummary()
                transientState.value = transientState.value.copy(usageSummary = summary)
            } else {
                val hasPerm = usageStatsRepository.hasUsageAccessPermission()
                transientState.value = transientState.value.copy(
                    usageSummary = DailyUsageSummary(hasPermission = hasPerm),
                )
            }
        }
    }

    fun setTheme(theme: MonochromeTheme) {
        viewModelScope.launch { settingsRepository.setTheme(theme) }
    }

    fun setTextScale(scale: TextScale) {
        viewModelScope.launch { settingsRepository.setTextScale(scale) }
    }

    fun setAutoOpenKeyboard(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoOpenKeyboard(enabled) }
    }

    fun setAutoLaunchSingleMatch(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoLaunchSingleMatch(enabled) }
    }

    fun setShowUsageStats(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowUsageStats(enabled)
            if (enabled) {
                val summary = usageStatsRepository.loadTodaySummary()
                transientState.value = transientState.value.copy(usageSummary = summary)
            }
        }
    }

    fun setShowBottomActions(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowBottomActions(enabled) }
    }

    fun setEnableSideSwipes(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setEnableSideSwipes(enabled) }
    }

    fun setShowBattery(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowBattery(enabled) }
    }

    fun setShowPrivateSpace(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowPrivateSpace(enabled) }
    }

    class Factory(
        private val appContext: Context,
        private val appRepository: AppRepository,
        private val settingsRepository: SettingsRepository,
        private val usageStatsRepository: UsageStatsRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LauncherViewModel(
                appContext = appContext,
                appRepository = appRepository,
                settingsRepository = settingsRepository,
                usageStatsRepository = usageStatsRepository,
            ) as T
        }
    }
}
