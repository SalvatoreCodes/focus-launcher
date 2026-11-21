package com.salvatorecodes.focuslauncher.model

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
)
