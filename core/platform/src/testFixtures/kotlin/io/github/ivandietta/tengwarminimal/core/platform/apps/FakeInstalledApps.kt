package io.github.ivandietta.tengwarminimal.core.platform.apps

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * [InstalledApps] for tests. It lists the apps it is given, in the order given, and records in
 * [opened] the ones that are opened.
 */
class FakeInstalledApps(apps: List<InstalledApp>? = null) : InstalledApps {
    private val _apps = MutableStateFlow(apps)
    private val _opened = mutableListOf<AppId>()

    override val apps: StateFlow<List<InstalledApp>?> = _apps.asStateFlow()

    val opened: List<AppId> = _opened

    /** Changes the installed apps, as an install or a removal would. */
    fun setApps(apps: List<InstalledApp>) {
        _apps.value = apps
    }

    override fun open(id: AppId): Boolean {
        _opened += id
        return true
    }
}

/** An app for tests, whose package and activity come from its [label]. */
fun installedApp(label: String, profileType: ProfileType = ProfileType.PERSONAL): InstalledApp {
    val packageName = "org.example." + label.lowercase().filter(Char::isLetterOrDigit)
    return InstalledApp(
        id = AppId(packageName, "$packageName.MainActivity", profileType.ordinal.toLong()),
        label = label,
        profileType = profileType,
    )
}
