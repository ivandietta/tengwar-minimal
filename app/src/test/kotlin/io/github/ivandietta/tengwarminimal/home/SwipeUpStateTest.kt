package io.github.ivandietta.tengwarminimal.home

import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Test

/** At this density, a dp is a pixel. Up is negative. */
class SwipeUpStateTest {
    private var swipes = 0
    private val state = SwipeUpState(Density(1f)) { swipes++ }

    @Test
    fun stop_quickFlickUp_isASwipeHoweverShort() {
        drag(distance = -10f, velocity = -125f)

        assertEquals(1, swipes)
    }

    @Test
    fun stop_slowDragUpFarEnough_isASwipe() {
        drag(distance = -56f, velocity = 0f)

        assertEquals(1, swipes)
    }

    @Test
    fun stop_slowDragUpNotFarEnough_isNotASwipe() {
        drag(distance = -55f, velocity = -124f)

        assertEquals(0, swipes)
    }

    @Test
    fun stop_dragUpThatEndsWithAFlickDown_isNotASwipe() {
        drag(distance = -200f, velocity = 125f)

        assertEquals(0, swipes)
    }

    @Test
    fun stop_dragDownThatEndsWithAFlickUp_isNotASwipe() {
        drag(distance = 200f, velocity = -125f)

        assertEquals(0, swipes)
    }

    @Test
    fun stop_secondDrag_doesNotAddTheDistanceOfTheFirst() {
        drag(distance = -40f, velocity = 0f)
        drag(distance = -40f, velocity = 0f)

        assertEquals(0, swipes)
    }

    private fun drag(distance: Float, velocity: Float) {
        state.start()
        state.draggableState.dispatchRawDelta(distance)
        state.stop(velocity)
    }
}
