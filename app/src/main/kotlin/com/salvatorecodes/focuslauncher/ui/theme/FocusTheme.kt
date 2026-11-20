package com.salvatorecodes.focuslauncher.ui.theme

import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.model.TextScale

@Immutable
data class FocusColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val muted: Color,
    val divider: Color,
    val isDark: Boolean,
)

private val OledBlackColors = FocusColors(
    background = Color(0xFF000000),
    surface = Color(0xFF111111),
    surfaceElevated = Color(0xFF1A1A1A),
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    secondary = Color(0xFF9E9E9E),
    muted = Color(0xFF666666),
    divider = Color(0xFF242424),
    isDark = true,
)

private val PaperWhiteColors = FocusColors(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFF4F4F4),
    surfaceElevated = Color(0xFFEBEBEB),
    primary = Color(0xFF000000),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF595959),
    muted = Color(0xFF8A8A8A),
    divider = Color(0xFFDCDCDC),
    isDark = false,
)

val LocalFocusColors = staticCompositionLocalOf { OledBlackColors }
val LocalFocusTextScale = staticCompositionLocalOf { 1.0f }

private fun buildMonochromeMaterialScheme(colors: FocusColors) =
    if (colors.isDark) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.surfaceElevated,
            onPrimaryContainer = colors.primary,
            secondary = colors.secondary,
            onSecondary = colors.onPrimary,
            secondaryContainer = colors.surfaceElevated,
            onSecondaryContainer = colors.primary,
            tertiary = colors.secondary,
            onTertiary = colors.onPrimary,
            tertiaryContainer = colors.surfaceElevated,
            onTertiaryContainer = colors.primary,
            background = colors.background,
            onBackground = colors.primary,
            surface = colors.surface,
            onSurface = colors.primary,
            surfaceVariant = colors.surfaceElevated,
            onSurfaceVariant = colors.secondary,
            surfaceContainerLowest = colors.background,
            surfaceContainerLow = colors.surface,
            surfaceContainer = colors.surface,
            surfaceContainerHigh = colors.surfaceElevated,
            surfaceContainerHighest = colors.surfaceElevated,
            outline = colors.divider,
            outlineVariant = colors.divider,
            error = colors.primary,
            onError = colors.onPrimary,
            errorContainer = colors.surfaceElevated,
            onErrorContainer = colors.primary,
            inverseSurface = colors.primary,
            inverseOnSurface = colors.onPrimary,
            inversePrimary = colors.onPrimary,
            scrim = Color(0xFF000000),
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.surfaceElevated,
            onPrimaryContainer = colors.primary,
            secondary = colors.secondary,
            onSecondary = colors.onPrimary,
            secondaryContainer = colors.surfaceElevated,
            onSecondaryContainer = colors.primary,
            tertiary = colors.secondary,
            onTertiary = colors.onPrimary,
            tertiaryContainer = colors.surfaceElevated,
            onTertiaryContainer = colors.primary,
            background = colors.background,
            onBackground = colors.primary,
            surface = colors.surface,
            onSurface = colors.primary,
            surfaceVariant = colors.surfaceElevated,
            onSurfaceVariant = colors.secondary,
            surfaceContainerLowest = colors.background,
            surfaceContainerLow = colors.surface,
            surfaceContainer = colors.surface,
            surfaceContainerHigh = colors.surfaceElevated,
            surfaceContainerHighest = colors.surfaceElevated,
            outline = colors.divider,
            outlineVariant = colors.divider,
            error = colors.primary,
            onError = colors.onPrimary,
            errorContainer = colors.surfaceElevated,
            onErrorContainer = colors.primary,
            inverseSurface = colors.primary,
            inverseOnSurface = colors.onPrimary,
            inversePrimary = colors.onPrimary,
            scrim = Color(0xFF000000),
        )
    }

private fun buildFocusTypography(scale: Float): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = (56f * scale).sp,
        lineHeight = (62f * scale).sp,
        fontFeatureSettings = "tnum",
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = (22f * scale).sp,
        lineHeight = (28f * scale).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = (18f * scale).sp,
        lineHeight = (24f * scale).sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = (18f * scale).sp,
        lineHeight = (24f * scale).sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = (15f * scale).sp,
        lineHeight = (20f * scale).sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = (12f * scale).sp,
        lineHeight = (16f * scale).sp,
        letterSpacing = 0.6.sp,
    ),
)

@Composable
fun FocusTheme(
    theme: MonochromeTheme = MonochromeTheme.OLED_BLACK,
    textScale: TextScale = TextScale.STANDARD,
    content: @Composable () -> Unit,
) {
    val focusColors = when (theme) {
        MonochromeTheme.OLED_BLACK -> OledBlackColors
        MonochromeTheme.PAPER_WHITE -> PaperWhiteColors
    }
    val selectionColors = TextSelectionColors(
        handleColor = focusColors.primary,
        backgroundColor = focusColors.primary.copy(alpha = 0.22f),
    )

    CompositionLocalProvider(
        LocalFocusColors provides focusColors,
        LocalFocusTextScale provides textScale.multiplier,
        LocalTextSelectionColors provides selectionColors,
    ) {
        MaterialTheme(
            colorScheme = buildMonochromeMaterialScheme(focusColors),
            typography = buildFocusTypography(textScale.multiplier),
            content = content,
        )
    }
}
