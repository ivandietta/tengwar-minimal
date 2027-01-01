package io.github.ivandietta.tengwarminimal.allapps

import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApp

/** What All apps shows: the apps, in order. */
data class AllAppsUiState(val apps: List<InstalledApp> = emptyList())
