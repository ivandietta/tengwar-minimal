package io.github.ivandietta.tengwarminimal.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The color roles of the design spec (section 2.1). UI code reads them from
 * [TengwarMinimalTheme.colors] and never uses a color value of its own, so a new palette only
 * changes this file.
 */
@Immutable
class TengwarColors(
    val background: Color,
    val onBackground: Color,
    val display: Color,
    val muted: Color,
    val disabled: Color,
    val groupSurface: Color,
    val card1: Color,
    val onCard1: Color,
    val card1Muted: Color,
    val card2: Color,
    val onCard2: Color,
    val card2Muted: Color,
    val card3: Color,
    val onCard3: Color,
    val card3Muted: Color,
    val chartBar: Color,
    val chartBarToday: Color,
    val habitDone: Color,
    val habitPending: Color,
)

/** Mono, light. */
internal val LightColors = TengwarColors(
    background = Color(0xFFF2F2F2),
    onBackground = Color(0xFF0D0D0D),
    display = Color(0xFF0D0D0D),
    muted = Color(0xFF666666),
    disabled = Color(0xFF8A8A8A),
    groupSurface = Color(0xFFFFFFFF),
    card1 = Color(0xFFFFFFFF),
    onCard1 = Color(0xFF0D0D0D),
    card1Muted = Color(0xFF666666),
    card2 = Color(0xFFFFFFFF),
    onCard2 = Color(0xFF0D0D0D),
    card2Muted = Color(0xFF666666),
    card3 = Color(0xFFFFFFFF),
    onCard3 = Color(0xFF0D0D0D),
    card3Muted = Color(0xFF666666),
    chartBar = Color(0xFF8F8F8F),
    chartBarToday = Color(0xFF0D0D0D),
    habitDone = Color(0xFF0D0D0D),
    habitPending = Color(0xFF8F8F8F),
)

/** Mono, dark. */
internal val DarkColors = TengwarColors(
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    display = Color(0xFFFFFFFF),
    muted = Color(0xFFA3A3A3),
    disabled = Color(0xFF6B6B6B),
    groupSurface = Color(0xFF161616),
    card1 = Color(0xFF161616),
    onCard1 = Color(0xFFFFFFFF),
    card1Muted = Color(0xFFA3A3A3),
    card2 = Color(0xFF161616),
    onCard2 = Color(0xFFFFFFFF),
    card2Muted = Color(0xFFA3A3A3),
    card3 = Color(0xFF161616),
    onCard3 = Color(0xFFFFFFFF),
    card3Muted = Color(0xFFA3A3A3),
    chartBar = Color(0xFF6B6B6B),
    chartBarToday = Color(0xFFFFFFFF),
    habitDone = Color(0xFFFFFFFF),
    habitPending = Color(0xFF6B6B6B),
)
