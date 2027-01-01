package io.github.ivandietta.tengwarminimal.core.platform.apps

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import android.os.Looper
import android.os.Process
import android.os.UserManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.util.ReflectionHelpers

// Android replaces a name that the fonts can't draw, and only native graphics have the fonts.
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en-rUS", shadows = [FakeLauncherApps::class, FakeProfileBadges::class])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AndroidInstalledAppsTest {
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val launcherApps = FakeLauncherApps.get()

    @Test
    fun apps_created_areReadAndSorted() = runTest {
        launcherApps.setApps("Clock", "Calculator")
        val scope = CoroutineScope(StandardTestDispatcher(testScheduler))

        val installedApps = AndroidInstalledApps(application, scope)

        assertNull(installedApps.apps.value)
        runCurrent()
        assertEquals(listOf("Calculator", "Clock"), installedApps.labels())
        scope.cancel()
    }

    @Test
    fun apps_thisApp_isNotListed() = runTest {
        launcherApps.setApps("Clock")
        launcherApps.addApp(application.packageName, "Tengwar Minimal")

        assertEquals(listOf("Clock"), installedApps().labels())
    }

    @Test
    fun apps_blankName_isThePackageName() = runTest {
        launcherApps.addApp("org.example.blank", " ")

        assertEquals(listOf("org.example.blank"), installedApps().labels())
    }

    @Test
    fun apps_appInstalled_appears() = runTest {
        launcherApps.setApps("Clock")
        val installedApps = installedApps()

        launcherApps.setApps("Clock", "Calculator")
        launcherApps.notifyListeners { onPackageAdded("any", Process.myUserHandle()) }
        idle()

        assertEquals(listOf("Calculator", "Clock"), installedApps.labels())
    }

    @Test
    fun apps_appRemoved_goes() = runTest {
        launcherApps.setApps("Clock", "Calculator")
        val installedApps = installedApps()

        launcherApps.setApps("Clock")
        launcherApps.notifyListeners { onPackageRemoved("any", Process.myUserHandle()) }
        idle()

        assertEquals(listOf("Clock"), installedApps.labels())
    }

    @Test
    fun apps_appUpdated_takesItsNewName() = runTest {
        launcherApps.addApp("org.example.app", "Clock")
        val installedApps = installedApps()

        launcherApps.setApps()
        launcherApps.addApp("org.example.app", "Clock and timer")
        launcherApps.notifyListeners { onPackageChanged("any", Process.myUserHandle()) }
        idle()

        assertEquals(listOf("Clock and timer"), installedApps.labels())
    }

    @Test
    fun apps_languageChanges_followTheOrderOfTheNewOne() = runTest {
        launcherApps.setApps("Nube", "Ñandú")
        val installedApps = installedApps()
        assertEquals(listOf("Ñandú", "Nube"), installedApps.labels())

        // In Spanish, ñ is a letter of its own, after n.
        RuntimeEnvironment.setQualifiers("+es-rES")
        application.onConfigurationChanged(application.resources.configuration)
        idle()

        assertEquals(listOf("Nube", "Ñandú"), installedApps.labels())
    }

    @Test
    fun apps_laterLanguageChanges_takeTheirNewNames() = runTest {
        launcherApps.addApp("org.example.clock", "Clock")
        val installedApps = installedApps()

        // The clock has no translation for the first language, so its name is in the second one.
        launcherApps.setApps()
        launcherApps.addApp("org.example.clock", "Reloj")
        val config = Configuration(application.resources.configuration)
        config.setLocales(LocaleList(Locale.US, Locale.forLanguageTag("es-ES")))
        application.onConfigurationChanged(config)
        idle()

        assertEquals(listOf("Reloj"), installedApps.labels())
    }

    @Test
    fun apps_profileAdded_appear() = runTest {
        launcherApps.setApps("Clock")
        val installedApps = installedApps()

        val work = launcherApps.addProfile(UserManager.USER_TYPE_PROFILE_MANAGED)
        launcherApps.setApps("Calendar", profile = work)
        application.sendBroadcast(Intent(Intent.ACTION_PROFILE_ADDED))
        idle()

        assertEquals(listOf("Calendar", "Clock"), installedApps.labels())
    }

    @Test
    fun apps_workProfileAddedBeforeAndroid14_appear() = runTest {
        setAndroidVersion(Build.VERSION_CODES.TIRAMISU)
        launcherApps.setApps("Clock")
        val installedApps = installedApps()

        val work = launcherApps.addProfile(UserManager.USER_TYPE_PROFILE_MANAGED)
        launcherApps.setApps("Calendar", profile = work)
        application.sendBroadcast(Intent(Intent.ACTION_MANAGED_PROFILE_ADDED))
        idle()

        assertEquals(listOf("Calendar", "Clock"), installedApps.labels())
    }

    @Test
    fun apps_otherProfiles_haveTheirType() = runTest {
        launcherApps.setApps("Clock")
        listOf(
            UserManager.USER_TYPE_PROFILE_MANAGED,
            UserManager.USER_TYPE_PROFILE_CLONE,
            "android.os.usertype.profile.NEW",
        ).forEach { launcherApps.setApps("Clock", profile = launcherApps.addProfile(it)) }

        assertEquals(
            listOf(
                ProfileType.PERSONAL,
                ProfileType.PERSONAL,
                ProfileType.CLONE,
                ProfileType.WORK,
            ),
            installedApps().apps.value?.map { it.profileType },
        )
    }

    @Test
    fun apps_otherProfilesBeforeAndroid15_areForWorkIfAndroidBadgesThem() = runTest {
        setAndroidVersion(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
        val work = launcherApps.addProfile(UserManager.USER_TYPE_PROFILE_MANAGED)
        val other = launcherApps.addProfile("android.os.usertype.profile.NEW")
        launcherApps.setApps("Clock", profile = work)
        launcherApps.setApps("Radio", profile = other)

        assertEquals(
            listOf("Clock" to ProfileType.WORK, "Radio" to ProfileType.PERSONAL),
            installedApps().apps.value?.map { it.label to it.profileType },
        )
    }

    @Test
    fun open_app_startsItInItsProfile() = runTest {
        val work = launcherApps.addProfile(UserManager.USER_TYPE_PROFILE_MANAGED)
        launcherApps.setApps("Clock", profile = work)
        val installedApps = installedApps()

        assertTrue(installedApps.open(installedApps.apps.value!!.single().id))

        val clock = ComponentName("org.example.clock", "org.example.clock.MainActivity")
        assertEquals(listOf(clock to work), launcherApps.opened)
    }

    @Test
    fun open_profileThatIsGone_doesNotOpen() = runTest {
        assertFalse(installedApps().open(AppId("org.example.clock", "MainActivity", 99)))
    }

    @Test
    fun open_appThatIsGone_doesNotOpen() = runTest {
        launcherApps.openError = ActivityNotFoundException()

        assertFalse(installedApps().open(clockId()))
    }

    @Test
    fun open_appThatAndroidRefuses_doesNotOpen() = runTest {
        launcherApps.openError = SecurityException()

        assertFalse(installedApps().open(clockId()))
    }

    @Test
    fun scope_cancelled_stopsListening() = runTest {
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler))
        AndroidInstalledApps(application, scope)
        assertTrue(isListening())

        scope.cancel()

        assertFalse(isListening())
    }

    /** The apps, read at once and again after every change, until the test ends. */
    private fun TestScope.installedApps() = AndroidInstalledApps(
        application,
        CoroutineScope(backgroundScope.coroutineContext + UnconfinedTestDispatcher(testScheduler)),
    )

    private fun AndroidInstalledApps.labels() = apps.value?.map { it.label }

    /** An app of the user, installed or not. */
    private fun clockId(): AppId {
        val userManager = application.getSystemService(UserManager::class.java)
        val profile = userManager.getSerialNumberForUser(Process.myUserHandle())
        return AppId("org.example.clock", "org.example.clock.MainActivity", profile)
    }

    /** Makes the code see this [version] of Android until the test ends (ADR-0002). */
    private fun setAndroidVersion(version: Int) =
        ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", version)

    /** Delivers what the test sent to the main thread. */
    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun isListening() = launcherApps.isListening ||
        shadowOf(application).registeredReceivers.any {
            it.intentFilter.hasAction(Intent.ACTION_PROFILE_ADDED)
        }
}
