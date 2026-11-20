package com.salvatorecodes.focuslauncher.ui.previews

import android.os.Process
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.AppKey
import com.salvatorecodes.focuslauncher.model.DailyUsageSummary
import com.salvatorecodes.focuslauncher.model.InstalledAppsState
import com.salvatorecodes.focuslauncher.model.LauncherSettings
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.model.ProfileType
import com.salvatorecodes.focuslauncher.ui.LauncherDestination
import com.salvatorecodes.focuslauncher.ui.LauncherUiState
import com.salvatorecodes.focuslauncher.ui.screens.AppDrawerScreen
import com.salvatorecodes.focuslauncher.ui.screens.HomeScreen
import com.salvatorecodes.focuslauncher.ui.screens.SettingsScreen
import com.salvatorecodes.focuslauncher.ui.theme.FocusTheme

private fun sampleApps(): List<AppEntry> {
    val user = Process.myUserHandle()
    return listOf(
        AppEntry(AppKey("org.thoughtcrime.securesms", "RoutingActivity", 0L), "Signal", ProfileType.PERSONAL, user, false, false),
        AppEntry(AppKey("com.android.dialer", "DialtactsActivity", 0L), "Phone", ProfileType.PERSONAL, user, true, false),
        AppEntry(AppKey("com.google.android.apps.maps", "MapsActivity", 0L), "Maps", ProfileType.PERSONAL, user, false, false),
        AppEntry(AppKey("md.obsidian", "MainActivity", 0L), "Obsidian", ProfileType.PERSONAL, user, false, false),
        AppEntry(AppKey("com.slack", "HomeActivity", 10L), "Slack", ProfileType.WORK, user, false, false),
    )
}

private fun sampleUiState(theme: MonochromeTheme = MonochromeTheme.OLED_BLACK): LauncherUiState {
    val apps = sampleApps()
    return LauncherUiState(
        destination = LauncherDestination.HOME,
        settings = LauncherSettings(
            pinnedApps = apps.take(4).map { it.key },
            theme = theme,
            autoOpenKeyboard = false,
        ),
        appsState = InstalledAppsState(regularApps = apps, isLoaded = true),
        pinnedEntries = apps.take(4),
        filteredRegularApps = apps,
        batteryPercent = 84,
        usageSummary = DailyUsageSummary(
            screenTimeMillis = 42 * 60_000L,
            unlockCount = 9,
            hasPermission = true,
        ),
        isDefaultHome = true,
    )
}

@Preview(showBackground = true)
@Composable
fun HomeScreenOledPreview() {
    val state = sampleUiState(MonochromeTheme.OLED_BLACK)
    FocusTheme(theme = state.settings.theme) {
        HomeScreen(
            state = state,
            onOpenDrawer = {},
            onOpenSettings = {},
            onLaunchApp = {},
            onOpenAppMenu = {},
            onOpenClock = {},
            onOpenCalendar = {},
            onOpenDialer = {},
            onOpenCamera = {},
            onOpenDigitalWellbeing = {},
            onOpenUsageAccess = {},
            onRequestDefaultHome = {},
            onDismissDefaultHomePrompt = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPaperPreview() {
    val state = sampleUiState(MonochromeTheme.PAPER_WHITE)
    FocusTheme(theme = state.settings.theme) {
        HomeScreen(
            state = state,
            onOpenDrawer = {},
            onOpenSettings = {},
            onLaunchApp = {},
            onOpenAppMenu = {},
            onOpenClock = {},
            onOpenCalendar = {},
            onOpenDialer = {},
            onOpenCamera = {},
            onOpenDigitalWellbeing = {},
            onOpenUsageAccess = {},
            onRequestDefaultHome = {},
            onDismissDefaultHomePrompt = {},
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
            onSetShowBattery = {},
            onSetAutoOpenKeyboard = {},
            onSetAutoLaunchSingleMatch = {},
            onSetShowPrivateSpace = {},
            onSetShowUsageStats = {},
            onOpenUsageAccess = {},
            onSetShowBottomActions = {},
            onSetEnableSideSwipes = {},
            onOpenDefaultHome = {},
            onOpenDigitalWellbeing = {},
            onOpenDeviceSettings = {},
        )
    }
}
