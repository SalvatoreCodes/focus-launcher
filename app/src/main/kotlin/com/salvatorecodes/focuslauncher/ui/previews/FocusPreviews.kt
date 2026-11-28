package com.salvatorecodes.focuslauncher.ui.previews

import android.os.Process
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.salvatorecodes.focuslauncher.challenge.ChallengeCategory
import com.salvatorecodes.focuslauncher.challenge.ChallengeDifficulty
import com.salvatorecodes.focuslauncher.challenge.MindChallenge
import com.salvatorecodes.focuslauncher.data.FlashlightState
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.AppKey
import com.salvatorecodes.focuslauncher.model.InstalledAppsState
import com.salvatorecodes.focuslauncher.model.LauncherSettings
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.model.ProfileType
import com.salvatorecodes.focuslauncher.ui.ChallengeSession
import com.salvatorecodes.focuslauncher.ui.LauncherDestination
import com.salvatorecodes.focuslauncher.ui.LauncherUiState
import com.salvatorecodes.focuslauncher.ui.screens.AppDrawerScreen
import com.salvatorecodes.focuslauncher.ui.screens.HomeScreen
import com.salvatorecodes.focuslauncher.ui.screens.MindChallengeScreen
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
            onSetMindChallengeEnabled = {},
            onSelectMindChallengeDifficulty = {},
            onToggleMindChallengeCategory = {},
            onStartPracticeChallenge = {},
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

@Preview(showBackground = true)
@Composable
fun MindChallengeMathPreview() {
    FocusTheme(theme = MonochromeTheme.OLED_BLACK) {
        MindChallengeScreen(
            session = ChallengeSession(
                challenge = MindChallenge.NumericInput(
                    id = "preview_math",
                    category = ChallengeCategory.MATH,
                    difficulty = ChallengeDifficulty.MEDIUM,
                    prompt = "19 × 7 = ?",
                    expectedAnswer = 133,
                ),
                targetAppLabel = "Maps",
                isPractice = false,
            ),
            onSubmitNumeric = {},
            onSubmitChoice = {},
            onNextPractice = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MindChallengeReadingPreview() {
    FocusTheme(theme = MonochromeTheme.OLED_BLACK) {
        MindChallengeScreen(
            session = ChallengeSession(
                challenge = MindChallenge.MultipleChoice(
                    id = "preview_reading",
                    category = ChallengeCategory.READING,
                    difficulty = ChallengeDifficulty.MEDIUM,
                    passage = "During a busy week, Maya tracked every interruption at her desk. Messages that took only 20 seconds to answer still cost her about 15 minutes of lost concentration afterward.",
                    prompt = "Why did brief 20-second messages slow Maya down so much?",
                    options = listOf(
                        "Regaining deep concentration took roughly 15 minutes each time",
                        "Her phone battery drained during work hours",
                        "She spent two hours typing each reply",
                        "Checking messages three times broke her schedule",
                    ),
                    correctIndex = 0,
                ),
                targetAppLabel = "YouTube",
                isPractice = false,
            ),
            onSubmitNumeric = {},
            onSubmitChoice = {},
            onNextPractice = {},
            onDismiss = {},
        )
    }
}
