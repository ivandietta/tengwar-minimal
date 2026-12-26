package io.github.ivandietta.tengwarminimal.core.designsystem.theme

import androidx.compose.ui.text.TextStyle
import org.junit.Assert.assertEquals
import org.junit.Test

/** Every style of the type scale keeps its tracking as a share of its size (spec, section 2.2). */
class TypographyTest {
    @Test
    fun everyStyle_letterSpacing_isInEm() {
        val notInEm = styles().filterValues { !it.letterSpacing.isEm }.keys

        assertEquals(emptySet<String>(), notInEm)
    }

    @Test
    fun clock_letterSpacingAtItsSize_isTheSpecsTracking() {
        val clock = Typography.clock

        assertEquals(-3f, clock.letterSpacing.value * clock.fontSize.value, 0.0001f)
    }

    /** The styles of [Typography] by name, read from its fields so that a new style is covered too. */
    private fun styles(): Map<String, TextStyle> = TengwarTypography::class.java.declaredFields
        .filter { it.type == TextStyle::class.java }
        .associate { field ->
            field.isAccessible = true
            field.name to field.get(Typography) as TextStyle
        }
}
