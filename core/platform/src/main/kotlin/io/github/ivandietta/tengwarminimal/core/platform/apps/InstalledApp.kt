package io.github.ivandietta.tengwarminimal.core.platform.apps

import android.icu.text.Collator
import java.util.Locale

/** An app that a launcher can open. */
data class InstalledApp(
    val id: AppId,
    /** The app's name, in the device's language. */
    val label: String,
    /** The type of the profile that the app is installed in. */
    val profileType: ProfileType,
)

/** The type of a profile. Apps with the same name are listed in this order. */
enum class ProfileType {
    /** The user's own profile, or one of a type that has no value here. */
    PERSONAL,

    /** The profile of second copies of apps, which the user keeps for another account. */
    CLONE,

    /** The profile that the user's company manages. */
    WORK,
}

/**
 * What tells one launchable app from another: the activity it opens on, and the profile it is
 * installed in. Every part stays the same across restarts, so an [AppId] can be stored.
 */
data class AppId(
    val packageName: String,
    val activityName: String,
    /** The profile's serial number, which Android never gives to another profile. */
    val profileSerialNumber: Long,
)

/** These apps in the alphabetical order of [locale], and then in the order of [ProfileType]. */
internal fun List<InstalledApp>.sortedByLabel(locale: Locale): List<InstalledApp> {
    val collator = Collator.getInstance(locale)
    return map { it to collator.getCollationKey(it.label) }
        .sortedWith(
            compareBy<Pair<InstalledApp, Comparable<*>>> { (_, key) -> key }
                .thenBy { (app, _) -> app.profileType }
                .thenBy { (app, _) -> app.id.packageName }
                .thenBy { (app, _) -> app.id.activityName },
        )
        .map { (app, _) -> app }
}
