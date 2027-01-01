package io.github.ivandietta.tengwarminimal.data

import kotlinx.serialization.Serializable

/**
 * What the core keeps on the device, in one DataStore (ADR-0001). It is stored as JSON: every
 * property needs a default value, which a file written before the property existed reads as, and
 * renaming one loses what was stored under the old name.
 */
@Serializable
data class CoreData(
    /** Whether the user has opened All apps with a swipe up, so Home no longer hints at it. */
    val hasSwipedUpForApps: Boolean = false,
)
