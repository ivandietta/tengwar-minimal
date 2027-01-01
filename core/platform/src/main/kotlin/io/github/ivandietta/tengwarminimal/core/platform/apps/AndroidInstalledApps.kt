package io.github.ivandietta.tengwarminimal.core.platform.apps

import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.ComponentCallbacks
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.res.Configuration
import android.os.Build
import android.os.Handler
import android.os.LocaleList
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * The [InstalledApps] of an Android device, from [LauncherApps]. It reads them in [scope] as soon as
 * it is created, and again after every change, so [scope] must run off the main thread.
 */
internal class AndroidInstalledApps(private val context: Context, scope: CoroutineScope) :
    InstalledApps {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    override val apps: StateFlow<List<InstalledApp>?> = changes()
        .map { readApps() }
        .stateIn(scope, SharingStarted.Eagerly, initialValue = null)

    override fun open(id: AppId): Boolean {
        val profile = userManager.getUserForSerialNumber(id.profileSerialNumber) ?: return false
        return try {
            launcherApps.startMainActivity(
                ComponentName(id.packageName, id.activityName),
                profile,
                null,
                null,
            )
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    /**
     * Emits once it is listening, and then whenever the list can change: an app is installed,
     * removed, updated or turned off; a profile, such as the work one, comes or goes; or the
     * languages change, and with them the names of the apps.
     */
    private fun changes(): Flow<Unit> = callbackFlow {
        val packages = PackagesCallback { trySend(Unit) }
        // With no handler, LauncherApps would need the looper of this thread, which has none.
        launcherApps.registerCallback(packages, Handler(Looper.getMainLooper()))
        val profiles = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(Unit)
            }
        }
        // Only the system sends these broadcasts, so the receiver stays closed to other apps.
        ContextCompat.registerReceiver(
            context,
            profiles,
            IntentFilter().apply { profileActions().forEach(::addAction) },
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        val languages = LanguagesCallback(locales()) { trySend(Unit) }
        context.registerComponentCallbacks(languages)
        trySend(Unit)
        awaitClose {
            launcherApps.unregisterCallback(packages)
            context.unregisterReceiver(profiles)
            context.unregisterComponentCallbacks(languages)
        }
    }.conflate()

    private fun readApps(): List<InstalledApp> =
        launcherApps.profiles.flatMap(::readApps).sortedByLabel(locales()[0])

    private fun readApps(profile: UserHandle): List<InstalledApp> = try {
        val type = typeOf(profile)
        val serialNumber = userManager.getSerialNumberForUser(profile)
        launcherApps.getActivityList(null, profile)
            .filter { it.componentName.packageName != context.packageName }
            .map { it.toInstalledApp(serialNumber, type) }
    } catch (_: SecurityException) {
        // The profile was removed after launcherApps.profiles listed it.
        emptyList()
    }

    /**
     * The type of [profile]. Android names it only from Android 15. Before it, the work profile is
     * the one whose apps get a badge in their names, for accessibility. Android 12 to 14 can badge
     * a clone profile too, and nothing tells it apart there.
     */
    private fun typeOf(profile: UserHandle): ProfileType = when {
        profile == Process.myUserHandle() -> ProfileType.PERSONAL

        Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM ->
            when (launcherApps.getLauncherUserInfo(profile)?.userType) {
                UserManager.USER_TYPE_PROFILE_CLONE -> ProfileType.CLONE
                UserManager.USER_TYPE_PROFILE_MANAGED -> ProfileType.WORK
                else -> ProfileType.PERSONAL
            }

        context.packageManager.getUserBadgedLabel(ANY_LABEL, profile) != ANY_LABEL ->
            ProfileType.WORK

        else -> ProfileType.PERSONAL
    }

    private fun locales(): LocaleList = context.resources.configuration.locales
}

private fun LauncherActivityInfo.toInstalledApp(profileSerialNumber: Long, type: ProfileType) =
    InstalledApp(
        id = AppId(componentName.packageName, componentName.className, profileSerialNumber),
        // Before Android 16, a name can come blank, or with spaces around it.
        label = label.toString().trim().ifEmpty { componentName.packageName },
        profileType = type,
    )

/** Calls [onChange] on every change that can add an app to the list, take it away or rename it. */
private class PackagesCallback(private val onChange: () -> Unit) : LauncherApps.Callback() {
    override fun onPackageAdded(packageName: String, user: UserHandle) = onChange()

    override fun onPackageRemoved(packageName: String, user: UserHandle) = onChange()

    override fun onPackageChanged(packageName: String, user: UserHandle) = onChange()

    override fun onPackagesAvailable(
        packageNames: Array<String>,
        user: UserHandle,
        replacing: Boolean,
    ) = onChange()

    override fun onPackagesUnavailable(
        packageNames: Array<String>,
        user: UserHandle,
        replacing: Boolean,
    ) = onChange()
}

/**
 * Calls [onChange] when the user's languages are no longer [locales], the ones from before. Each of
 * them counts: an app with no translation for the first one shows its name in a later one.
 */
private class LanguagesCallback(private var locales: LocaleList, private val onChange: () -> Unit) :
    ComponentCallbacks {
    override fun onConfigurationChanged(newConfig: Configuration) {
        if (newConfig.locales == locales) return
        locales = newConfig.locales
        onChange()
    }

    @Deprecated("ComponentCallbacks deprecates it, and still asks for it.")
    override fun onLowMemory() = Unit
}

/** A name to try the badge of a profile on. */
private const val ANY_LABEL = "App"

/**
 * What Android announces when a profile comes or goes: any profile from Android 14, and only the
 * work profile before it.
 */
private fun profileActions(): List<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        listOf(Intent.ACTION_PROFILE_ADDED, Intent.ACTION_PROFILE_REMOVED)
    } else {
        listOf(Intent.ACTION_MANAGED_PROFILE_ADDED, Intent.ACTION_MANAGED_PROFILE_REMOVED)
    }
