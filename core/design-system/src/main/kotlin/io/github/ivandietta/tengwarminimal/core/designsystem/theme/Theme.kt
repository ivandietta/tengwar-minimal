package io.github.ivandietta.tengwarminimal.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LocalTengwarColors = staticCompositionLocalOf { LightColors }
private val LocalTengwarTypography = staticCompositionLocalOf { Typography }

/**
 * The app's theme: Mono in light or dark, following the system theme, and the type scale in
 * Inter (design spec, section 2). It wraps [MaterialTheme], with every Material color taken from
 * Mono, so Material components match the rest of the UI.
 */
@Composable
fun TengwarMinimalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    CompositionLocalProvider(
        LocalTengwarColors provides colors,
        LocalTengwarTypography provides Typography,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = MaterialTypography,
            content = content,
        )
    }
}

/** The spec's color roles and type scale, for the composables inside [TengwarMinimalTheme]. */
object TengwarMinimalTheme {
    val colors: TengwarColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTengwarColors.current

    val typography: TengwarTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalTengwarTypography.current
}

private val LightColorScheme = LightColors.toColorScheme()
private val DarkColorScheme = DarkColors.toColorScheme()

/**
 * Every slot of Material's color scheme, from Mono's roles. Screens and dialogs sit on the
 * background, containers on the card color, outlines and placeholders are muted, and the accent
 * colors are the text color, as the spec's primary buttons are. Mono has no error color: an error
 * shows in text, never in color alone (spec, section 6). The surface tint is the surface itself,
 * so elevation doesn't tint anything.
 */
private fun TengwarColors.toColorScheme(): ColorScheme = ColorScheme(
    primary = onBackground,
    onPrimary = background,
    primaryContainer = card1,
    onPrimaryContainer = onCard1,
    inversePrimary = background,
    secondary = muted,
    onSecondary = background,
    secondaryContainer = card1,
    onSecondaryContainer = onCard1,
    tertiary = onBackground,
    onTertiary = background,
    tertiaryContainer = card1,
    onTertiaryContainer = onCard1,
    background = background,
    onBackground = onBackground,
    surface = background,
    onSurface = onBackground,
    surfaceVariant = card1,
    onSurfaceVariant = muted,
    surfaceTint = background,
    inverseSurface = onBackground,
    inverseOnSurface = background,
    error = onBackground,
    onError = background,
    errorContainer = card1,
    onErrorContainer = onCard1,
    outline = muted,
    outlineVariant = chartBar,
    scrim = Color.Black,
    surfaceBright = card1,
    surfaceDim = background,
    surfaceContainer = card1,
    surfaceContainerHigh = card1,
    surfaceContainerHighest = card1,
    surfaceContainerLow = card1,
    surfaceContainerLowest = card1,
    primaryFixed = card1,
    primaryFixedDim = card1,
    onPrimaryFixed = onCard1,
    onPrimaryFixedVariant = card1Muted,
    secondaryFixed = card1,
    secondaryFixedDim = card1,
    onSecondaryFixed = onCard1,
    onSecondaryFixedVariant = card1Muted,
    tertiaryFixed = card1,
    tertiaryFixedDim = card1,
    onTertiaryFixed = onCard1,
    onTertiaryFixedVariant = card1Muted,
)
