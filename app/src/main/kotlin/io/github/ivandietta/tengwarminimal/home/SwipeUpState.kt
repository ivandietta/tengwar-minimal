package io.github.ivandietta.tengwarminimal.home

import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

/**
 * Tells a swipe up from any other vertical drag. When the finger lifts, it counts as one if it is a
 * quick flick up, or a slow drag that went up far enough and doesn't end with a flick down.
 */
internal class SwipeUpState(density: Density, private val onSwipeUp: () -> Unit) {
    private val minDistance = with(density) { 56.dp.toPx() }
    private val minFlickVelocity = with(density) { 125.dp.toPx() }
    private var distance = 0f

    /** Up is negative, for the distance and for the velocity. */
    val draggableState = DraggableState { delta -> distance += delta }

    fun start() {
        distance = 0f
    }

    /** Ends the drag at this [velocity], in pixels per second. */
    fun stop(velocity: Float) {
        val isSwipeUp = when {
            velocity <= -minFlickVelocity -> distance < 0
            velocity >= minFlickVelocity -> false
            else -> distance <= -minDistance
        }
        if (isSwipeUp) onSwipeUp()
    }
}

@Composable
internal fun rememberSwipeUpState(onSwipeUp: () -> Unit): SwipeUpState {
    val density = LocalDensity.current
    val currentOnSwipeUp by rememberUpdatedState(onSwipeUp)
    return remember(density) { SwipeUpState(density) { currentOnSwipeUp() } }
}
