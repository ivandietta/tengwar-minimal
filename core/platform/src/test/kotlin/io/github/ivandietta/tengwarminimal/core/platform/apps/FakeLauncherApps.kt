package io.github.ivandietta.tengwarminimal.core.platform.apps

import android.content.ComponentName
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.LauncherUserInfo
import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.test.core.app.ApplicationProvider
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadow.api.Shadow
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/**
 * The [LauncherApps] of the tests. Robolectric's own shadow lists apps too, but it has no profiles
 * and opens nothing.
 */
@Implements(LauncherApps::class)
class FakeLauncherApps {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val userManager = context.getSystemService(UserManager::class.java)
    private val profileTypes = mutableMapOf<UserHandle, String>()
    private val activities = mutableMapOf<UserHandle, List<LauncherActivityInfo>>()
    private val callbacks = mutableMapOf<LauncherApps.Callback, Handler>()

    /** The activities opened, each with its profile. */
    val opened = mutableListOf<Pair<ComponentName, UserHandle>>()

    /** What opening an app throws, if anything. */
    var openError: RuntimeException? = null

    val isListening: Boolean get() = callbacks.isNotEmpty()

    /** Adds a profile of this [type], such as [UserManager.USER_TYPE_PROFILE_MANAGED]. */
    fun addProfile(type: String): UserHandle {
        val profiles = userManager.userProfiles
        shadowOf(userManager).addProfile(0, profiles.size + 9, type, 0)
        return (userManager.userProfiles - profiles).single().also { profileTypes[it] = type }
    }

    /** The type that [addProfile] gave this [profile], or null for the user's own. */
    fun typeOf(profile: UserHandle): String? = profileTypes[profile]

    /** Makes the apps with these [labels] the only ones of the [profile]. */
    fun setApps(vararg labels: String, profile: UserHandle = Process.myUserHandle()) {
        activities[profile] = labels.map { activity(packageNameOf(it), it, profile) }
    }

    /** Adds an app of the user with this [packageName] and [label]. */
    fun addApp(packageName: String, label: String) {
        val profile = Process.myUserHandle()
        activities[profile] = activities[profile].orEmpty() + activity(packageName, label, profile)
    }

    /** Tells the listeners about a change, in the way that [notify] says. */
    fun notifyListeners(notify: LauncherApps.Callback.() -> Unit) =
        callbacks.forEach { (callback, handler) -> handler.post { callback.notify() } }

    private fun activity(
        packageName: String,
        label: String,
        profile: UserHandle,
    ): LauncherActivityInfo {
        val info = ActivityInfo().apply {
            this.packageName = packageName
            name = "$packageName.MainActivity"
            nonLocalizedLabel = label
            applicationInfo = ApplicationInfo().apply { this.packageName = packageName }
        }
        // Only Android creates these objects, so their constructors are not public.
        val internalClass = Class.forName("android.content.pm.LauncherActivityInfoInternal")
        val statesClass = Class.forName("android.content.pm.IncrementalStatesInfo")
        val internal = ReflectionHelpers.callConstructor(
            internalClass,
            ClassParameter.from(ActivityInfo::class.java, info),
            ClassParameter(statesClass, null),
            ClassParameter.from(UserHandle::class.java, profile),
            ClassParameter.from(Boolean::class.javaPrimitiveType, false),
        )
        return ReflectionHelpers.callConstructor(
            LauncherActivityInfo::class.java,
            ClassParameter.from(Context::class.java, context),
            ClassParameter(internalClass, internal),
        )
    }

    @Implementation
    fun getProfiles(): List<UserHandle> = userManager.userProfiles

    @Implementation
    fun getActivityList(packageName: String?, user: UserHandle): List<LauncherActivityInfo> =
        activities[user].orEmpty().filter {
            packageName == null || it.componentName.packageName == packageName
        }

    @Implementation
    fun getLauncherUserInfo(user: UserHandle): LauncherUserInfo {
        val builder = ReflectionHelpers.callConstructor(
            Class.forName("android.content.pm.LauncherUserInfo\$Builder"),
            ClassParameter.from(String::class.java, profileTypes.getValue(user)),
            ClassParameter.from(
                Int::class.javaPrimitiveType,
                userManager.getSerialNumberForUser(user).toInt(),
            ),
        )
        return ReflectionHelpers.callInstanceMethod(builder, "build")
    }

    @Implementation
    fun registerCallback(callback: LauncherApps.Callback, handler: Handler) {
        callbacks[callback] = handler
    }

    @Implementation
    fun unregisterCallback(callback: LauncherApps.Callback) {
        callbacks -= callback
    }

    @Implementation
    fun startMainActivity(
        component: ComponentName,
        user: UserHandle,
        sourceBounds: Rect?,
        opts: Bundle?,
    ) {
        openError?.let { throw it }
        opened += component to user
    }

    companion object {
        /** The fake behind the [LauncherApps] that the app gets. */
        fun get(): FakeLauncherApps {
            val context: Context = ApplicationProvider.getApplicationContext()
            return Shadow.extract(context.getSystemService(LauncherApps::class.java))
        }

        fun packageNameOf(label: String): String =
            "org.example." + label.lowercase().filter { it in 'a'..'z' }
    }
}
