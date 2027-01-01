package io.github.ivandietta.tengwarminimal.core.platform.apps

import kotlinx.coroutines.flow.StateFlow

/**
 * The apps that the launcher lists and opens: every launchable app of the user and of their other
 * profiles, such as the work one, without this app.
 */
interface InstalledApps {
    /**
     * The apps, in the alphabetical order of the device's language, kept current while the process
     * lives. Null until they are read for the first time.
     */
    val apps: StateFlow<List<InstalledApp>?>

    /**
     * Opens the app with this [id], in its profile, and tells whether Android accepted it. An app
     * that is no longer there doesn't open, and nothing else happens.
     */
    fun open(id: AppId): Boolean
}
