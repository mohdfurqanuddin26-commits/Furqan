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

private val MordenceDarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = OnCyan,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanBright,
    secondary = TealSecondary,
    onSecondary = OnCyan,
    secondaryContainer = TealContainer,
    onSecondaryContainer = TealSecondary,
    tertiary = AmberNotice,
    onTertiary = ObsidianBase,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberNotice,
    background = ObsidianBase,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBase,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianElevated,
    surfaceContainerHigh = ObsidianHighest,
    surfaceContainerHighest = ObsidianHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    error = CoralError,
    onError = ObsidianBase,
    errorContainer = CoralContainer,
    onErrorContainer = CoralError
)

private val MordenceShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MordenceTheme(
    textScale: Float = 1.0f,
    layoutDirection: LayoutDirection = LocalLayoutDirection.current,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = MordenceDarkColorScheme,
            typography = buildMordenceTypography(textScale),
            shapes = MordenceShapes,
            content = content
        )
    }
}
