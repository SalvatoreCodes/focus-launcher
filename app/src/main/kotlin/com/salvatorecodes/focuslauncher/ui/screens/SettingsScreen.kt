package com.salvatorecodes.focuslauncher.ui.screens

import android.os.Build
import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvatorecodes.focuslauncher.challenge.ChallengeCategory
import com.salvatorecodes.focuslauncher.challenge.ChallengeDifficulty
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.model.TextScale
import com.salvatorecodes.focuslauncher.timer.AppTimerPolicy
import com.salvatorecodes.focuslauncher.ui.LauncherUiState
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusColors
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusTextScale

@Composable
fun SettingsScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onSelectTheme: (MonochromeTheme) -> Unit,
    onSelectTextScale: (TextScale) -> Unit,
    onOpenNoteAppPicker: () -> Unit,
    onOpenTimedApps: () -> Unit,
    onOpenAppGuardSettings: () -> Unit,
    onOpenOwnAppInfo: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onCancelActiveTimer: () -> Unit,
    onSetMindChallengeEnabled: (Boolean) -> Unit,
    onSelectMindChallengeDifficulty: (ChallengeDifficulty) -> Unit,
    onToggleMindChallengeCategory: (ChallengeCategory) -> Unit,
    onStartPracticeChallenge: () -> Unit,
    onSetAutoOpenKeyboard: (Boolean) -> Unit,
    onSetAutoLaunchSingleMatch: (Boolean) -> Unit,
    onSetShowPrivateSpace: (Boolean) -> Unit,
    onOpenDefaultHome: () -> Unit,
    onOpenDigitalWellbeing: () -> Unit,
    onOpenDeviceSettings: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(min = 48.dp)
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onBack)
                    .semantics { contentDescription = "Back" },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "←",
                    color = colors.primary,
                    fontSize = (20f * scale).sp,
                )
            }
            Text(
                text = "Settings",
                color = colors.primary,
                fontSize = (20f * scale).sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp),
            )
        }

        HorizontalDivider(color = colors.divider)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
        ) {
            SettingsSectionHeader("Appearance")

            SettingsChoiceGroup(
                title = "Theme",
                options = listOf(
                    MonochromeTheme.OLED_BLACK to "OLED Black",
                    MonochromeTheme.PAPER_WHITE to "Paper White",
                ),
                selected = state.settings.theme,
                onSelect = onSelectTheme,
            )

            SettingsChoiceGroup(
                title = "Text size",
                options = listOf(
                    TextScale.COMPACT to "Compact",
                    TextScale.STANDARD to "Standard",
                    TextScale.LARGE to "Large",
                ),
                selected = state.settings.textScale,
                onSelect = onSelectTextScale,
            )

            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(top = 8.dp))
            SettingsSectionHeader("Gestures")

            SettingsActionRow(
                title = "Note-taking app",
                status = state.noteApp?.label ?: "Not set · Choose",
                onClick = onOpenNoteAppPicker,
            )

            SettingsInfoRow(title = "Slide right → left", detail = "All apps")
            SettingsInfoRow(title = "Slide down → up", detail = "Google")
            SettingsInfoRow(
                title = "Slide left → right",
                detail = state.noteApp?.label ?: "Ask on swipe",
            )
            SettingsInfoRow(title = "Long-press Home", detail = "Settings")

            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(top = 8.dp))
            SettingsSectionHeader("App Timers")

            val timedCount = state.settings.timedApps.size
            SettingsActionRow(
                title = "Timed apps",
                status = when (timedCount) {
                    0 -> "None"
                    1 -> "1 app"
                    else -> "$timedCount apps"
                },
                onClick = onOpenTimedApps,
            )

            SettingsActionRow(
                title = "Recents guard",
                status = if (state.isAppGuardEnabled) "Active" else "Off · Tap to enable",
                onClick = onOpenAppGuardSettings,
            )

            if (!state.isAppGuardEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                SettingsActionRow(
                    title = "Allow restricted settings",
                    status = "App info · ⋮ menu",
                    onClick = onOpenOwnAppInfo,
                )
            }

            SettingsActionRow(
                title = "Auto-close permission",
                status = if (state.canDrawOverlays) "Granted" else "Tap to grant",
                onClick = onOpenOverlaySettings,
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU || !state.hasNotificationPermission) {
                SettingsActionRow(
                    title = "Timer notification",
                    status = if (state.hasNotificationPermission) "Allowed" else "Tap to allow",
                    onClick = onRequestNotificationPermission,
                )
            }

            state.activeTimer?.let { timer ->
                val remaining = AppTimerPolicy.formatRemaining(
                    AppTimerPolicy.remainingMillis(
                        timer.endElapsedRealtimeMillis,
                        SystemClock.elapsedRealtime(),
                    ),
                )
                SettingsActionRow(
                    title = "Active · ${timer.appLabel}",
                    status = "$remaining · End",
                    onClick = onCancelActiveTimer,
                )
            }

            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(top = 8.dp))
            SettingsSectionHeader("Mind Exercises")

            SettingsToggleRow(
                title = "Mind exercise before timer",
                subtitle = "Solve a short brain challenge before choosing 15, 30, or 60 min",
                checked = state.settings.mindChallengeEnabled,
                onCheckedChange = onSetMindChallengeEnabled,
            )

            SettingsChoiceGroup(
                title = "Difficulty",
                options = listOf(
                    ChallengeDifficulty.EASY to "Easy",
                    ChallengeDifficulty.MEDIUM to "Medium",
                    ChallengeDifficulty.HARD to "Hard",
                ),
                selected = state.settings.mindChallengeDifficulty,
                onSelect = onSelectMindChallengeDifficulty,
            )

            val enabledCategories = state.settings.mindChallengeCategories
            SettingsToggleRow(
                title = "Math",
                subtitle = "Arithmetic, order of operations, and algebra",
                checked = ChallengeCategory.MATH in enabledCategories,
                onCheckedChange = { onToggleMindChallengeCategory(ChallengeCategory.MATH) },
            )
            SettingsToggleRow(
                title = "Sudoku",
                subtitle = "4×4 and 6×6 logic number grids",
                checked = ChallengeCategory.SUDOKU in enabledCategories,
                onCheckedChange = { onToggleMindChallengeCategory(ChallengeCategory.SUDOKU) },
            )
            SettingsToggleRow(
                title = "Visual patterns",
                subtitle = "Geometric and dot-grid pattern matrices",
                checked = ChallengeCategory.VISUAL_PATTERN in enabledCategories,
                onCheckedChange = { onToggleMindChallengeCategory(ChallengeCategory.VISUAL_PATTERN) },
            )
            SettingsToggleRow(
                title = "Number patterns",
                subtitle = "Find the next number in a sequence",
                checked = ChallengeCategory.SEQUENCE in enabledCategories,
                onCheckedChange = { onToggleMindChallengeCategory(ChallengeCategory.SEQUENCE) },
            )
            SettingsToggleRow(
                title = "Memory",
                subtitle = "Grid square recall and forward/reverse digit span",
                checked = ChallengeCategory.MEMORY in enabledCategories,
                onCheckedChange = { onToggleMindChallengeCategory(ChallengeCategory.MEMORY) },
            )
            SettingsToggleRow(
                title = "Reading comprehension",
                subtitle = "Short paragraph with a comprehension question",
                checked = ChallengeCategory.READING in enabledCategories,
                onCheckedChange = { onToggleMindChallengeCategory(ChallengeCategory.READING) },
            )
            SettingsToggleRow(
                title = "Words",
                subtitle = "Unscramble, analogies, and odd-one-out puzzles",
                checked = ChallengeCategory.WORD in enabledCategories,
                onCheckedChange = { onToggleMindChallengeCategory(ChallengeCategory.WORD) },
            )
            SettingsToggleRow(
                title = "Logic puzzles",
                subtitle = "Ordering, calendar, and deduction problems",
                checked = ChallengeCategory.LOGIC in enabledCategories,
                onCheckedChange = { onToggleMindChallengeCategory(ChallengeCategory.LOGIC) },
            )

            SettingsActionRow(
                title = "Test an exercise",
                status = "Practice →",
                onClick = onStartPracticeChallenge,
            )

            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(top = 8.dp))
            SettingsSectionHeader("Search & Drawer")

            SettingsToggleRow(
                title = "Auto-open keyboard",
                subtitle = "Focus search immediately when opening All apps",
                checked = state.settings.autoOpenKeyboard,
                onCheckedChange = onSetAutoOpenKeyboard,
            )

            SettingsToggleRow(
                title = "Auto-launch single match",
                subtitle = "Open app immediately when search narrows to one result",
                checked = state.settings.autoLaunchSingleMatch,
                onCheckedChange = onSetAutoLaunchSingleMatch,
            )

            if (state.appsState.privateProfileHandle != null) {
                SettingsToggleRow(
                    title = "Show Private Space in list",
                    subtitle = "When off, search 'private space' to show",
                    checked = state.settings.showPrivateSpace,
                    onCheckedChange = onSetShowPrivateSpace,
                )
            }

            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(top = 8.dp))
            SettingsSectionHeader("Android System")

            SettingsActionRow(
                title = "Default home app",
                status = if (state.isDefaultHome) "Focus" else "Not set",
                onClick = onOpenDefaultHome,
            )

            SettingsActionRow(
                title = "Digital Wellbeing",
                status = "System settings",
                onClick = onOpenDigitalWellbeing,
            )

            SettingsActionRow(
                title = "Device Settings",
                status = "System settings",
                onClick = onOpenDeviceSettings,
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Text(
        text = title.uppercase(),
        color = colors.muted,
        fontSize = (11f * scale).sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun <T> SettingsChoiceGroup(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 10.dp),
    ) {
        Text(
            text = title,
            color = colors.primary,
            fontSize = (16f * scale).sp,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for ((value, label) in options) {
                val isSelected = value == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .background(if (isSelected) colors.primary else colors.surface)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) colors.primary else colors.divider,
                        )
                        .clickable { onSelect(value) }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) colors.onPrimary else colors.secondary,
                        fontSize = (13f * scale).sp,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = title,
                color = colors.primary,
                fontSize = (16f * scale).sp,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = colors.muted,
                fontSize = (13f * scale).sp,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onPrimary,
                checkedTrackColor = colors.primary,
                checkedBorderColor = colors.primary,
                uncheckedThumbColor = colors.secondary,
                uncheckedTrackColor = colors.surface,
                uncheckedBorderColor = colors.divider,
            ),
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    status: String,
    onClick: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = colors.primary,
            fontSize = (16f * scale).sp,
        )
        Text(
            text = status,
            color = colors.secondary,
            fontSize = (13f * scale).sp,
        )
    }
}

@Composable
private fun SettingsInfoRow(
    title: String,
    detail: String,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = colors.secondary,
            fontSize = (14f * scale).sp,
        )
        Text(
            text = detail,
            color = colors.muted,
            fontSize = (13f * scale).sp,
        )
    }
}
