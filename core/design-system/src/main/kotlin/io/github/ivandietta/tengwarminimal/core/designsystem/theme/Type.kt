package io.github.ivandietta.tengwarminimal.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.ivandietta.tengwarminimal.core.designsystem.R

/**
 * The type scale of the design spec (section 2.2). UI code reads it from
 * [TengwarMinimalTheme.typography].
 */
@Immutable
class TengwarTypography(
    val clock: TextStyle,
    val date: TextStyle,
    val cardLabel: TextStyle,
    val cardValue: TextStyle,
    val cardTitle: TextStyle,
    val habitLabel: TextStyle,
    val pinnedApp: TextStyle,
    val hint: TextStyle,
    val screenTitle: TextStyle,
    val body: TextStyle,
    val supporting: TextStyle,
    val onboardingTitle: TextStyle,
    val appListItem: TextStyle,
    val tag: TextStyle,
)

/** The weights of the type scale. Each one is an instance of Inter's variable `wght` axis. */
private val InterWeights = listOf(
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold,
)

/**
 * Inter, from the variable font bundled in `res/font`, with its optical size (the `opsz` axis) set
 * to [size], as the spec asks: large text gets Inter's display design and small text its text
 * design. The font clamps the axis to its range, 14 to 32.
 */
private fun interFamily(size: TextUnit): FontFamily = FontFamily(
    InterWeights.map { weight ->
        Font(
            resId = R.font.inter_variable,
            weight = weight,
            variationSettings = FontVariation.Settings(
                weight,
                FontStyle.Normal,
                FontVariation.opticalSizing(size),
            ),
        )
    },
)

/**
 * A style of the type scale. [letterSpacing] is the spec's tracking at [size], and the style keeps
 * it as a share of the size (em), as section 2.2 of the spec asks.
 */
private fun interStyle(
    size: TextUnit,
    lineHeight: TextUnit,
    weight: FontWeight,
    letterSpacing: TextUnit = 0.sp,
): TextStyle = TextStyle(
    fontFamily = interFamily(size),
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = (letterSpacing.value / size.value).em,
)

internal val Typography = TengwarTypography(
    clock = interStyle(84.sp, 88.sp, FontWeight.SemiBold, (-3).sp),
    date = interStyle(17.sp, 24.sp, FontWeight.SemiBold),
    cardLabel = interStyle(14.sp, 20.sp, FontWeight.Medium),
    cardValue = interStyle(26.sp, 32.sp, FontWeight.Bold, (-0.5).sp),
    cardTitle = interStyle(17.sp, 24.sp, FontWeight.SemiBold),
    habitLabel = interStyle(13.sp, 16.sp, FontWeight.Medium),
    pinnedApp = interStyle(26.sp, 32.sp, FontWeight.Medium, (-0.3).sp),
    hint = interStyle(13.sp, 20.sp, FontWeight.Medium),
    screenTitle = interStyle(22.sp, 28.sp, FontWeight.SemiBold),
    body = interStyle(16.sp, 24.sp, FontWeight.Normal),
    supporting = interStyle(14.sp, 20.sp, FontWeight.Normal),
    onboardingTitle = interStyle(32.sp, 40.sp, FontWeight.SemiBold, (-0.5).sp),
    appListItem = interStyle(20.sp, 28.sp, FontWeight.Normal),
    tag = interStyle(12.sp, 16.sp, FontWeight.Medium),
)

/** Material's own styles in Inter, for the Material components the screens use. */
private fun TextStyle.inInter(): TextStyle = copy(fontFamily = interFamily(fontSize))

/**
 * Material's type scale in Inter. The slots that Material components use for the spec's roles
 * take the spec's styles: top bar titles, list rows, text fields and supporting text.
 */
internal val MaterialTypography = Typography().let { baseline ->
    baseline.copy(
        displayLarge = baseline.displayLarge.inInter(),
        displayMedium = baseline.displayMedium.inInter(),
        displaySmall = baseline.displaySmall.inInter(),
        headlineLarge = Typography.onboardingTitle,
        headlineMedium = baseline.headlineMedium.inInter(),
        headlineSmall = baseline.headlineSmall.inInter(),
        titleLarge = Typography.screenTitle,
        titleMedium = baseline.titleMedium.inInter(),
        titleSmall = baseline.titleSmall.inInter(),
        bodyLarge = Typography.body,
        bodyMedium = Typography.supporting,
        bodySmall = baseline.bodySmall.inInter(),
        labelLarge = baseline.labelLarge.inInter(),
        labelMedium = baseline.labelMedium.inInter(),
        labelSmall = baseline.labelSmall.inInter(),
    )
}
