package com.salvatorecodes.focuslauncher.model

const val MAX_PINNED_APPS = 8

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
    val pinnedApps: List<AppKey> = emptyList(),
    val theme: MonochromeTheme = MonochromeTheme.OLED_BLACK,
    val textScale: TextScale = TextScale.STANDARD,
    val autoOpenKeyboard: Boolean = true,
    val autoLaunchSingleMatch: Boolean = false,
    val showUsageStats: Boolean = true,
    val showBottomActions: Boolean = true,
    val enableSideSwipes: Boolean = true,
    val showBattery: Boolean = true,
    val showPrivateSpace: Boolean = true,
)
