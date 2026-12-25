package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val CrashboomDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = OnNeon,
    primaryContainer = NeonGreenContainer,
    onPrimaryContainer = NeonGreen,
    secondary = NeonYellow,
    onSecondary = OnNeon,
    secondaryContainer = NeonYellowContainer,
    onSecondaryContainer = NeonYellow,
    tertiary = TelegramBlue,
    onTertiary = TextPrimary,
    tertiaryContainer = TelegramBlueContainer,
    onTertiaryContainer = TelegramBlue,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = ObsidianBg,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianBorder,
    outlineVariant = ColorAlpha.borderSubtle,
    error = CrashRed,
    onError = TextPrimary,
    errorContainer = CrashRedContainer,
    onErrorContainer = CrashRed
)

private object ColorAlpha {
    val borderSubtle = ObsidianBorder.copy(alpha = 0.55f)
}

private val CrashboomShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CrashboomBetTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = CrashboomDarkColorScheme,
            typography = Typography,
            shapes = CrashboomShapes,
            content = content
        )
    }
}
