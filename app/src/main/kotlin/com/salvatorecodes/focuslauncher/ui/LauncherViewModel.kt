package com.salvatorecodes.focuslauncher.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.salvatorecodes.focuslauncher.data.AppRepository
import com.salvatorecodes.focuslauncher.data.AppSearchFilter
import com.salvatorecodes.focuslauncher.data.FlashlightController
import com.salvatorecodes.focuslauncher.data.FlashlightState
import com.salvatorecodes.focuslauncher.data.PrivateSpaceQuery
import com.salvatorecodes.focuslauncher.data.SearchableItem
import com.salvatorecodes.focuslauncher.data.SettingsRepository
import com.salvatorecodes.focuslauncher.data.SystemActions
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.AppShortcutEntry
import com.salvatorecodes.focuslauncher.model.InstalledAppsState
import com.salvatorecodes.focuslauncher.model.LauncherSettings
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.model.TextScale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
    val filteredRegularApps: List<AppEntry> = emptyList(),
    val filteredPrivateApps: List<AppEntry> = emptyList(),
    val showPrivateContainer: Boolean = false,
    val searchQuery: String = "",
    val selectedAppForSheet: AppEntry? = null,
    val selectedAppShortcuts: List<AppShortcutEntry> = emptyList(),
    val noteApp: AppEntry? = null,
    val showNoteAppPicker: Boolean = false,
    val launchAfterNotePick: Boolean = false,
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val flashlightState: FlashlightState = FlashlightState(),
    val isDefaultHome: Boolean = true,
)

private data class TransientState(
    val destination: LauncherDestination = LauncherDestination.HOME,
    val settingsReturnDestination: LauncherDestination = LauncherDestination.HOME,
    val searchQuery: String = "",
    val selectedAppForSheet: AppEntry? = null,
    val selectedAppShortcuts: List<AppShortcutEntry> = emptyList(),
    val showNoteAppPicker: Boolean = false,
    val launchAfterNotePick: Boolean = false,
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val isDefaultHome: Boolean = true,
)

class LauncherViewModel(
    private val appContext: Context,
    private val appRepository: AppRepository,
    private val settingsRepository: SettingsRepository,
    private val flashlightController: FlashlightController,
) : ViewModel() {

    private val transientState = MutableStateFlow(
        TransientState(isDefaultHome = SystemActions.isDefaultHomeLauncher(appContext)),
    )

    private var latestSettings: LauncherSettings = LauncherSettings()

    val uiState: StateFlow<LauncherUiState> = combine(
        transientState,
        settingsRepository.settingsFlow,
        appRepository.appsState,
        flashlightController.state,
    ) { transient, settings, appsState, flashlightState ->
        latestSettings = settings

        val noteApp = settings.noteAppKey?.let { key ->
            appsState.regularApps.firstOrNull { it.key == key }
        }

        val filteredRegular = AppSearchFilter.filterAndRank(
            items = appsState.regularApps.map { SearchableItem(it, it.label) },
            rawQuery = transient.searchQuery,
        )

        val trimmed = transient.searchQuery.trim()
        val privateQuery = PrivateSpaceQuery.parsePrivateSpaceQuery(transient.searchQuery)
        val showPrivateContainer = appsState.privateProfileHandle != null &&
            (privateQuery.showPrivateSpace || (trimmed.isEmpty() && settings.showPrivateSpace))

        val filteredPrivate = if (!showPrivateContainer || appsState.isPrivateSpaceLocked) {
            emptyList()
        } else if (privateQuery.filterQuery.isEmpty()) {
            appsState.privateApps
        } else {
            AppSearchFilter.filterAndRank(
                items = appsState.privateApps.map { SearchableItem(it, it.label) },
                rawQuery = privateQuery.filterQuery,
            )
        }

        LauncherUiState(
            destination = transient.destination,
            settings = settings,
            appsState = appsState,
            filteredRegularApps = filteredRegular,
            filteredPrivateApps = filteredPrivate,
            showPrivateContainer = showPrivateContainer,
            searchQuery = transient.searchQuery,
            selectedAppForSheet = transient.selectedAppForSheet,
            selectedAppShortcuts = transient.selectedAppShortcuts,
            noteApp = noteApp,
            showNoteAppPicker = transient.showNoteAppPicker,
            launchAfterNotePick = transient.launchAfterNotePick,
            currentTimeMillis = transient.currentTimeMillis,
            flashlightState = flashlightState,
            isDefaultHome = transient.isDefaultHome,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(
            flashlightState = flashlightController.state.value,
            isDefaultHome = transientState.value.isDefaultHome,
        ),
    )

    fun openDrawer() {
        transientState.value = transientState.value.copy(
            destination = LauncherDestination.DRAWER,
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
            showNoteAppPicker = false,
            launchAfterNotePick = false,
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
            showNoteAppPicker = false,
            launchAfterNotePick = false,
        )
        refreshSystemState()
    }

    fun closeSettings() {
        val current = transientState.value
        transientState.value = current.copy(
            destination = current.settingsReturnDestination,
            showNoteAppPicker = false,
            launchAfterNotePick = false,
        )
    }

    fun returnHome() {
        transientState.value = transientState.value.copy(
            destination = LauncherDestination.HOME,
            settingsReturnDestination = LauncherDestination.HOME,
            searchQuery = "",
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
            showNoteAppPicker = false,
            launchAfterNotePick = false,
        )
    }

    fun toggleFlashlight() {
        flashlightController.toggle()
    }

    fun onSwipeLeftToRight() {
        val key = latestSettings.noteAppKey
        val entry = if (key != null) {
            appRepository.appsState.value.regularApps.firstOrNull { it.key == key }
        } else {
            null
        }
        if (entry != null && appRepository.launchApp(entry)) {
            returnHome()
            return
        }
        transientState.value = transientState.value.copy(
            showNoteAppPicker = true,
            launchAfterNotePick = true,
        )
    }

    fun openNoteAppPickerFromSettings() {
        transientState.value = transientState.value.copy(
            showNoteAppPicker = true,
            launchAfterNotePick = false,
        )
    }

    fun dismissNoteAppPicker() {
        transientState.value = transientState.value.copy(
            showNoteAppPicker = false,
            launchAfterNotePick = false,
        )
    }

    fun selectNoteApp(entry: AppEntry) {
        val shouldLaunch = transientState.value.launchAfterNotePick
        transientState.value = transientState.value.copy(
            showNoteAppPicker = false,
            launchAfterNotePick = false,
        )
        viewModelScope.launch {
            settingsRepository.setNoteApp(entry.key)
        }
        if (shouldLaunch) {
            launchApp(entry)
        }
    }

    fun clearNoteApp() {
        viewModelScope.launch {
            settingsRepository.setNoteApp(null)
        }
    }

    fun setNoteAppFromSheet(entry: AppEntry) {
        dismissAppMenu()
        viewModelScope.launch {
            settingsRepository.setNoteApp(entry.key)
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        val current = transientState.value
        val privateQuery = PrivateSpaceQuery.parsePrivateSpaceQuery(newQuery)
        val isTypingForward = newQuery.trim().length > current.searchQuery.trim().length
        if (latestSettings.autoLaunchSingleMatch &&
            !privateQuery.showPrivateSpace &&
            isTypingForward &&
            newQuery.trim().length >= 2
        ) {
            val regularMatches = AppSearchFilter.filterAndRank(
                items = appRepository.appsState.value.regularApps.map { SearchableItem(it, it.label) },
                rawQuery = newQuery,
            )
            if (regularMatches.size == 1 && appRepository.launchApp(regularMatches.first())) {
                returnHome()
                return
            }
        }
        transientState.value = current.copy(searchQuery = newQuery)
    }

    fun launchTopSearchMatch() {
        val state = uiState.value
        val privateQuery = PrivateSpaceQuery.parsePrivateSpaceQuery(state.searchQuery)
        val target = if (privateQuery.showPrivateSpace && !state.appsState.isPrivateSpaceLocked) {
            state.filteredPrivateApps.firstOrNull() ?: state.filteredRegularApps.firstOrNull()
        } else {
            state.filteredRegularApps.firstOrNull()
        }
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

    fun updateTime(timeMillis: Long) {
        transientState.value = transientState.value.copy(currentTimeMillis = timeMillis)
    }

    fun refreshSystemState() {
        transientState.value = transientState.value.copy(
            currentTimeMillis = System.currentTimeMillis(),
            isDefaultHome = SystemActions.isDefaultHomeLauncher(appContext),
        )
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

    fun setShowPrivateSpace(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowPrivateSpace(enabled) }
    }

    class Factory(
        private val appContext: Context,
        private val appRepository: AppRepository,
        private val settingsRepository: SettingsRepository,
        private val flashlightController: FlashlightController,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LauncherViewModel(
                appContext = appContext,
                appRepository = appRepository,
                settingsRepository = settingsRepository,
                flashlightController = flashlightController,
            ) as T
        }
    }
}
