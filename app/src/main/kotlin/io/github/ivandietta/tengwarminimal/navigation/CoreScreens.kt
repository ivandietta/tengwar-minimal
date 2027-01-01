package io.github.ivandietta.tengwarminimal.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.metadata
import androidx.navigation3.ui.NavDisplay
import io.github.ivandietta.tengwarminimal.allapps.AllAppsRoute
import io.github.ivandietta.tengwarminimal.home.HomeRoute

/** The core's screens. */
internal fun EntryProviderScope<NavKey>.coreScreens(navigator: Navigator) {
    entry<HomeKey> {
        HomeRoute(onOpenAllApps = { navigator.open(AllAppsKey) })
    }
    entry<AllAppsKey>(metadata = allAppsTransitions()) {
        AllAppsRoute()
    }
}

/** All apps slides up over Home, and back down. */
internal fun allAppsTransitions(): Map<String, Any> = metadata {
    put(NavDisplay.TransitionKey) { slideUpOverTheScreenBelow() }
    put(NavDisplay.PopTransitionKey) { slideDownOffTheScreenBelow() }
    put(NavDisplay.PredictivePopTransitionKey) { slideDownOffTheScreenBelow() }
}

private fun AnimatedContentTransitionScope<*>.slideUpOverTheScreenBelow(): ContentTransform =
    slideInVertically(tween(SLIDE_MILLIS)) { height -> height } togetherWith
        ExitTransition.KeepUntilTransitionsFinished

private fun slideDownOffTheScreenBelow(): ContentTransform =
    EnterTransition.None togetherWith slideOutVertically(tween(SLIDE_MILLIS)) { height -> height }

private const val SLIDE_MILLIS = 250
