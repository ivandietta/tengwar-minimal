package io.github.ivandietta.tengwarminimal.home

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

/**
 * Calls [onSwipeUp] when a swipe up ends, wherever on this element it started. A drag that Android
 * cancels, as when the screen goes off halfway, is not one: `Modifier.draggable` would report its
 * end like any other.
 */
internal fun Modifier.swipeUp(onSwipeUp: () -> Unit): Modifier = pointerInput(onSwipeUp) {
    awaitEachGesture {
        val velocityTracker = VelocityTracker()
        var distance = 0f

        fun drag(change: PointerInputChange, delta: Float) {
            velocityTracker.addPointerInputChange(change)
            distance += delta
            change.consume()
        }

        // The buttons under the finger consume the first touch, and still a swipe can start there.
        val down = awaitFirstDown(requireUnconsumed = false)
        velocityTracker.addPointerInputChange(down)
        val start = awaitVerticalTouchSlopOrCancellation(down.id, ::drag) ?: return@awaitEachGesture
        val isCancelled = !verticalDrag(start.id) { drag(it, it.positionChange().y) }
        if (isCancelled) return@awaitEachGesture

        // The finger lifted, which tells the tracker whether it had stopped before.
        currentEvent.changes.forEach(velocityTracker::addPointerInputChange)
        if (isSwipeUp(distance, velocityTracker.calculateVelocity().y)) onSwipeUp()
    }
}

/**
 * Whether a vertical drag of this [distance], in pixels, which ends at this [velocity], in pixels
 * per second, is a swipe up: a quick flick up, or a slow drag that went up far enough and doesn't
 * end with a flick down. Up is negative.
 */
internal fun Density.isSwipeUp(distance: Float, velocity: Float): Boolean {
    val minDistance = 56.dp.toPx()
    val minFlickVelocity = 125.dp.toPx()
    return when {
        velocity <= -minFlickVelocity -> distance < 0
        velocity >= minFlickVelocity -> false
        else -> distance <= -minDistance
    }
}
