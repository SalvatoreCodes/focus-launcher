package com.salvatorecodes.focuslauncher.model

import com.salvatorecodes.focuslauncher.challenge.ChallengeCategory
import com.salvatorecodes.focuslauncher.challenge.ChallengeDifficulty

enum class MonochromeTheme {
    OLED_BLACK,
    PAPER_WHITE,
}

enum class TextScale(val multiplier: Float) {
    COMPACT(0.9f),
    STANDARD(1.0f),
    LARGE(1.15f),
}

data class LauncherSettings(
    val theme: MonochromeTheme = MonochromeTheme.OLED_BLACK,
    val textScale: TextScale = TextScale.STANDARD,
    val autoOpenKeyboard: Boolean = true,
    val autoLaunchSingleMatch: Boolean = false,
    val showPrivateSpace: Boolean = false,
    val noteAppKey: AppKey? = null,
    val timedApps: Set<AppKey> = emptySet(),
    val mindChallengeEnabled: Boolean = true,
    val mindChallengeDifficulty: ChallengeDifficulty = ChallengeDifficulty.MEDIUM,
    val mindChallengeCategories: Set<ChallengeCategory> = ChallengeCategory.entries.toSet(),
)
