package io.github.ivandietta.tengwarminimal.allapps

import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApp

/** What All apps shows: every app in order or, in a search, the ones found, the best match first. */
data class AllAppsUiState(
    val apps: List<InstalledApp> = emptyList(),
    /** The text that found [apps], or empty when they are every app. */
    val query: String = "",
) {
    val isSearch: Boolean get() = query.isNotEmpty()
}
