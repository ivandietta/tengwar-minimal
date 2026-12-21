package io.github.ivandietta.tengwarminimal.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Every color pair of the design spec meets its contrast rule (section 2.1), in both palettes.
 * A new color role gets its pairs here, in the same change that adds it to the spec.
 */
class ContrastTest {
    @Test
    fun lightPalette_everyPair_meetsItsRule() {
        assertEquals(emptyList<String>(), failures(specPairs(LightColors)))
    }

    @Test
    fun darkPalette_everyPair_meetsItsRule() {
        assertEquals(emptyList<String>(), failures(specPairs(DarkColors)))
    }

    @Test
    fun failures_pairJustBelowItsRule_isReported() {
        // #777777 on white is 4.48:1, just below the 4.5:1 of small text; #767676 is 4.54:1.
        val below = ContrastPair("below", Color(0xFF777777), Color.White, Rule.SmallText)
        val above = ContrastPair("above", Color(0xFF767676), Color.White, Rule.SmallText)

        assertEquals(
            listOf("below: 4.48:1, needs 4.5:1"),
            failures(listOf(below, above)),
        )
    }

    @Test
    fun contrastRatio_blackOnWhite_is21To1() {
        assertEquals(21.0, contrastRatio(Color.Black, Color.White), 0.001)
    }
}

/** The minimum contrast of each rule in section 2.1 of the spec. */
private enum class Rule(val minimum: Double) {
    SmallText(4.5),
    LargeText(3.0),
    Graphic(3.0),
    DisabledText(3.0),
}

private class ContrastPair(
    val name: String,
    val foreground: Color,
    val background: Color,
    val rule: Rule,
)

/** The pairs the spec draws: text on what is behind it, and bars and squares on their card. */
private fun specPairs(colors: TengwarColors): List<ContrastPair> = with(colors) {
    listOf(
        ContrastPair("onBackground on background", onBackground, background, Rule.SmallText),
        ContrastPair("muted on background", muted, background, Rule.SmallText),
        ContrastPair("display on background", display, background, Rule.LargeText),
        ContrastPair("primary button text", background, onBackground, Rule.SmallText),
        ContrastPair("onBackground on groupSurface", onBackground, groupSurface, Rule.SmallText),
        ContrastPair("muted on groupSurface", muted, groupSurface, Rule.SmallText),
        ContrastPair("onCard1 on card1", onCard1, card1, Rule.SmallText),
        ContrastPair("card1Muted on card1", card1Muted, card1, Rule.SmallText),
        ContrastPair("onCard2 on card2", onCard2, card2, Rule.SmallText),
        ContrastPair("card2Muted on card2", card2Muted, card2, Rule.SmallText),
        ContrastPair("onCard3 on card3", onCard3, card3, Rule.SmallText),
        ContrastPair("card3Muted on card3", card3Muted, card3, Rule.SmallText),
        ContrastPair("chartBar on card1", chartBar, card1, Rule.Graphic),
        ContrastPair("chartBarToday on card1", chartBarToday, card1, Rule.Graphic),
        ContrastPair("habitDone on card3", habitDone, card3, Rule.Graphic),
        ContrastPair("habitPending on card3", habitPending, card3, Rule.Graphic),
        ContrastPair("disabled on background", disabled, background, Rule.DisabledText),
        ContrastPair("disabled on groupSurface", disabled, groupSurface, Rule.DisabledText),
    )
}

/** The pairs below their rule's minimum, each with its ratio rounded to two decimals. */
private fun failures(pairs: List<ContrastPair>): List<String> = pairs
    .map { pair -> pair to contrastRatio(pair.foreground, pair.background) }
    .filter { (pair, ratio) -> ratio < pair.rule.minimum }
    .map { (pair, ratio) ->
        String.format(Locale.ROOT, "%s: %.2f:1, needs %.1f:1", pair.name, ratio, pair.rule.minimum)
    }

/** The WCAG contrast ratio, from 1:1 to 21:1. [luminance] is WCAG's relative luminance. */
private fun contrastRatio(first: Color, second: Color): Double {
    val lighter = maxOf(first.luminance(), second.luminance()).toDouble()
    val darker = minOf(first.luminance(), second.luminance()).toDouble()
    return (lighter + 0.05) / (darker + 0.05)
}
