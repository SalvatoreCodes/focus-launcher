package com.salvatorecodes.focuslauncher.ui.previews

import android.os.Process
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.salvatorecodes.focuslauncher.challenge.ChallengeCategory
import com.salvatorecodes.focuslauncher.challenge.ChallengeDifficulty
import com.salvatorecodes.focuslauncher.challenge.MatrixTile
import com.salvatorecodes.focuslauncher.challenge.MindChallenge
import com.salvatorecodes.focuslauncher.challenge.PatternFill
import com.salvatorecodes.focuslauncher.challenge.PatternShape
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
        isAppGuardEnabled = true,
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
            onOpenAppGuardSettings = {},
            onOpenOwnAppInfo = {},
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
            onOpenAppGuardSettings = {},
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
            onSubmitText = {},
            onSubmitChoice = {},
            onSubmitSudoku = {},
            onSubmitVisualMatrix = {},
            onSubmitGridMemory = {},
            onSubmitDigitMemory = {},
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
            onSubmitText = {},
            onSubmitChoice = {},
            onSubmitSudoku = {},
            onSubmitVisualMatrix = {},
            onSubmitGridMemory = {},
            onSubmitDigitMemory = {},
            onNextPractice = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MindChallengeSudokuPreview() {
    FocusTheme(theme = MonochromeTheme.OLED_BLACK) {
        MindChallengeScreen(
            session = ChallengeSession(
                challenge = MindChallenge.Sudoku(
                    id = "preview_sudoku",
                    category = ChallengeCategory.SUDOKU,
                    difficulty = ChallengeDifficulty.EASY,
                    prompt = "Complete the 4×4 Sudoku (use digits 1–4)",
                    gridSize = 4,
                    boxRows = 2,
                    boxCols = 2,
                    givenGrid = listOf(
                        1, 0, 3, 4,
                        3, 4, 1, 0,
                        2, 1, 0, 3,
                        0, 3, 2, 1,
                    ),
                    solutionGrid = listOf(
                        1, 2, 3, 4,
                        3, 4, 1, 2,
                        2, 1, 4, 3,
                        4, 3, 2, 1,
                    ),
                ),
                targetAppLabel = "Instagram",
                isPractice = false,
            ),
            onSubmitNumeric = {},
            onSubmitText = {},
            onSubmitChoice = {},
            onSubmitSudoku = {},
            onSubmitVisualMatrix = {},
            onSubmitGridMemory = {},
            onSubmitDigitMemory = {},
            onNextPractice = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MindChallengeVisualMatrixPreview() {
    val cells = listOf(
        MatrixTile.Geometric(PatternShape.CIRCLE, PatternFill.SOLID, count = 1),
        MatrixTile.Geometric(PatternShape.SQUARE, PatternFill.OUTLINE, count = 2),
        MatrixTile.Geometric(PatternShape.TRIANGLE, PatternFill.DOUBLE, count = 3),
        MatrixTile.Geometric(PatternShape.SQUARE, PatternFill.OUTLINE, count = 2),
        MatrixTile.Geometric(PatternShape.TRIANGLE, PatternFill.DOUBLE, count = 3),
        MatrixTile.Geometric(PatternShape.CIRCLE, PatternFill.SOLID, count = 1),
        MatrixTile.Geometric(PatternShape.TRIANGLE, PatternFill.DOUBLE, count = 3),
        MatrixTile.Geometric(PatternShape.CIRCLE, PatternFill.SOLID, count = 1),
        null,
    )
    val answer = MatrixTile.Geometric(PatternShape.SQUARE, PatternFill.OUTLINE, count = 2)
    FocusTheme(theme = MonochromeTheme.OLED_BLACK) {
        MindChallengeScreen(
            session = ChallengeSession(
                challenge = MindChallenge.VisualMatrix(
                    id = "preview_vispat",
                    category = ChallengeCategory.VISUAL_PATTERN,
                    difficulty = ChallengeDifficulty.HARD,
                    prompt = "Which tile completes the pattern?",
                    cells = cells,
                    options = listOf(
                        answer,
                        MatrixTile.Geometric(PatternShape.SQUARE, PatternFill.SOLID, count = 2),
                        MatrixTile.Geometric(PatternShape.CIRCLE, PatternFill.OUTLINE, count = 2),
                        MatrixTile.Geometric(PatternShape.SQUARE, PatternFill.OUTLINE, count = 3),
                    ),
                    correctIndex = 0,
                ),
                targetAppLabel = "YouTube",
                isPractice = false,
            ),
            onSubmitNumeric = {},
            onSubmitText = {},
            onSubmitChoice = {},
            onSubmitSudoku = {},
            onSubmitVisualMatrix = {},
            onSubmitGridMemory = {},
            onSubmitDigitMemory = {},
            onNextPractice = {},
            onDismiss = {},
        )
    }
}
