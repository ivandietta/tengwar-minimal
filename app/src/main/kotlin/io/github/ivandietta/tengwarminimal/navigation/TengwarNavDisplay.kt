package io.github.ivandietta.tengwarminimal.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay

/**
 * Shows the screen on top of [navigator]'s back stack, out of [screens]. Each screen has a saved
 * state and view models of its own, which last until it closes.
 */
@Composable
internal fun TengwarNavDisplay(
    navigator: Navigator,
    screens: (NavKey) -> NavEntry<NavKey>,
    modifier: Modifier = Modifier,
) {
    val entries = rememberDecoratedNavEntries(
        backStack = navigator.backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = screens,
    )
    if (navigator.isHomeAlone) {
        // The other screens close only once they are among the entries above, even if they were
        // never shown: that is what clears the state that they saved.
        LaunchedEffect(navigator) { navigator.closeScreensAboveHome() }
    }
    key(navigator.display) {
        NavDisplay(
            entries = if (navigator.isHomeAlone) entries.take(1) else entries,
            modifier = modifier,
            onBack = navigator::goBack,
        )
    }
}
