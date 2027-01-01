package io.github.ivandietta.tengwarminimal.core.platform.apps

import android.os.UserHandle
import android.os.UserManager
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowApplicationPackageManager

/**
 * Adds the badge that Android puts in the names of the work profile's apps, for the profiles of
 * [FakeLauncherApps]. In Robolectric's own shadow, no profile has one.
 */
@Implements(className = "android.app.ApplicationPackageManager")
class FakeProfileBadges : ShadowApplicationPackageManager() {
    @Implementation
    fun getUserBadgedLabel(label: CharSequence, user: UserHandle): CharSequence =
        when (FakeLauncherApps.get().typeOf(user)) {
            UserManager.USER_TYPE_PROFILE_MANAGED -> "Work $label"
            else -> label
        }
}
