package io.github.ivandietta.tengwarminimal.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * Opens and closes screens: the last key of [backStack] is the screen on top, and the first one is
 * Home, which never closes. The activity holds it, and not the composition, since a press of the
 * Home button can reach the activity before it has a composition.
 */
@Stable
internal class Navigator(val backStack: NavBackStack<NavKey>) {
    /**
     * Which display shows the screens. A new display shows its first screen at once, while the same
     * one moves from one screen to the next with their transitions.
     */
    var display by mutableIntStateOf(0)
        private set

    /** Whether Home shows alone, with the screens above it about to close. */
    var isHomeAlone by mutableStateOf(false)
        private set

    /** Opens the screen of [key], unless it is already on top, as after two quick taps. */
    fun open(key: NavKey) {
        if (backStack.last() != key) backStack.add(key)
    }

    /** Closes the screen on top, unless it is Home. */
    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    /**
     * Goes to Home, as the Home button asks. When the user [isLooking] at the screen on top, it
     * closes with its transition. When they come from another app, all they see is Home.
     */
    fun returnToHome(isLooking: Boolean) {
        when {
            backStack.size == 1 -> Unit

            isLooking -> closeScreensAboveHome()

            else -> {
                display++
                isHomeAlone = true
            }
        }
    }

    /** Leaves only Home open. */
    fun closeScreensAboveHome() {
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        isHomeAlone = false
    }
}
