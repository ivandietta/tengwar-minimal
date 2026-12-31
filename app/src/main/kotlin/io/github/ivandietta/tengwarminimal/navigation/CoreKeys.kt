package io.github.ivandietta.tengwarminimal.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Home's main page, always at the bottom of the back stack. */
@Serializable
data object HomeKey : NavKey

/** The list of every app. */
@Serializable
data object AllAppsKey : NavKey
