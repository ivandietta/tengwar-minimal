package io.github.ivandietta.tengwarminimal.home

import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Test

/** At this density, a dp is a pixel. Up is negative. */
class SwipeUpTest {
    private val density = Density(1f)

    @Test
    fun isSwipeUp_quickFlickUp_isOneHoweverShort() {
        assertIsSwipeUp(true, distance = -10f, velocity = -125f)
    }

    @Test
    fun isSwipeUp_slowDragUp_isOneOnlyIfItGoesFarEnough() {
        assertIsSwipeUp(true, distance = -56f, velocity = 0f)
        assertIsSwipeUp(false, distance = -55f, velocity = -124f)
    }

    @Test
    fun isSwipeUp_dragUpThatEndsWithAFlickDown_isNotOne() {
        assertIsSwipeUp(false, distance = -200f, velocity = 125f)
    }

    @Test
    fun isSwipeUp_dragDownThatEndsWithAFlickUp_isNotOne() {
        assertIsSwipeUp(false, distance = 200f, velocity = -125f)
    }

    private fun assertIsSwipeUp(expected: Boolean, distance: Float, velocity: Float) =
        assertEquals(expected, density.isSwipeUp(distance, velocity))
}
