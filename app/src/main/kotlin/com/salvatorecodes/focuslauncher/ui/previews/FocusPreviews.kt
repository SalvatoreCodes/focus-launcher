package com.salvatorecodes.focuslauncher.ui.previews

import android.os.Process
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.salvatorecodes.focuslauncher.data.FlashlightState
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.AppKey
import com.salvatorecodes.focuslauncher.model.InstalledAppsState
import com.salvatorecodes.focuslauncher.model.LauncherSettings
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.model.ProfileType
import com.salvatorecodes.focuslauncher.ui.LauncherDestination
import com.salvatorecodes.focuslauncher.ui.LauncherUiState
import com.salvatorecodes.focuslauncher.ui.screens.AppDrawerScreen
import com.salvatorecodes.focuslauncher.ui.screens.HomeScreen
import com.salvatorecodes.focuslauncher.ui.screens.SettingsScreen
import com.salvatorecodes.focuslauncher.ui.screens.TimedAppsScreen
import com.salvatorecodes.focuslauncher.ui.theme.FocusTheme

private fun sampleApps(): List<AppEntry> {
    val user = Process.myUserHandle()
    return listOf(
        AppEntry(AppKey("app.affine.pro", "MainActivity", 0L), "AFFiNE", ProfileType.PERSONAL, user, false, false),
        AppEntry(AppKey("com.android.dialer", "DialtactsActivity", 0L), "Phone", ProfileType.PERSONAL, user, true, false),
        AppEntry(AppKey("com.google.android.apps.maps", "MapsActivity", 0L), "Maps", ProfileType.PERSONAL, user, false, false),
        AppEntry(AppKey("md.obsidian", "MainActivity", 0L), "Obsidian", ProfileType.PERSONAL, user, false, false),
        AppEntry(AppKey("com.slack", "HomeActivity", 10L), "Slack", ProfileType.WORK, user, false, false),
    )
}

private fun sampleUiState(
    theme: MonochromeTheme = MonochromeTheme.OLED_BLACK,
    flashOn: Boolean = false,
): LauncherUiState {
    val apps = sampleApps()
    return LauncherUiState(
        destination = LauncherDestination.HOME,
        settings = LauncherSettings(
            theme = theme,
            autoOpenKeyboard = false,
            noteAppKey = apps.first().key,
            timedApps = setOf(apps[2].key),
        ),
        appsState = InstalledAppsState(regularApps = apps, isLoaded = true),
        filteredRegularApps = apps,
        noteApp = apps.first(),
        flashlightState = FlashlightState(isAvailable = true, isOn = flashOn),
        isDefaultHome = true,
        canDrawOverlays = true,
    )
}

@Preview(showBackground = true)
@Composable
fun HomeScreenOledPreview() {
    val state = sampleUiState(MonochromeTheme.OLED_BLACK, flashOn = false)
    FocusTheme(theme = state.settings.theme) {
        HomeScreen(
            state = state,
            onOpenDrawer = {},
            onOpenGoogle = {},
            onOpenNoteApp = {},
            onOpenSettings = {},
            onOpenClock = {},
            onOpenCalendar = {},
            onToggleFlashlight = {},
            onOpenCamera = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenFlashOnPaperPreview() {
    val state = sampleUiState(MonochromeTheme.PAPER_WHITE, flashOn = true)
    FocusTheme(theme = state.settings.theme) {
        HomeScreen(
            state = state,
            onOpenDrawer = {},
            onOpenGoogle = {},
            onOpenNoteApp = {},
            onOpenSettings = {},
            onOpenClock = {},
            onOpenCalendar = {},
            onToggleFlashlight = {},
            onOpenCamera = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AppDrawerScreenPreview() {
    val state = sampleUiState(MonochromeTheme.OLED_BLACK)
    FocusTheme(theme = state.settings.theme) {
        AppDrawerScreen(
            state = state,
            onQueryChange = {},
            onLaunchTopMatch = {},
            onLaunchApp = {},
            onOpenAppMenu = {},
            onToggleWorkProfile = {},
            onTogglePrivateSpace = {},
            onBackHome = {},
            onOpenSettings = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    val state = sampleUiState(MonochromeTheme.OLED_BLACK)
    FocusTheme(theme = state.settings.theme) {
        SettingsScreen(
            state = state,
            onBack = {},
            onSelectTheme = {},
            onSelectTextScale = {},
            onOpenNoteAppPicker = {},
            onOpenTimedApps = {},
            onOpenOverlaySettings = {},
            onRequestNotificationPermission = {},
            onCancelActiveTimer = {},
            onSetAutoOpenKeyboard = {},
            onSetAutoLaunchSingleMatch = {},
            onSetShowPrivateSpace = {},
            onOpenDefaultHome = {},
            onOpenDigitalWellbeing = {},
            onOpenDeviceSettings = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TimedAppsScreenPreview() {
    val state = sampleUiState(MonochromeTheme.OLED_BLACK)
    FocusTheme(theme = state.settings.theme) {
        TimedAppsScreen(
            state = state,
            onBack = {},
            onToggleTimedApp = {},
            onClearAll = {},
            onOpenOverlaySettings = {},
        )
    }
}
