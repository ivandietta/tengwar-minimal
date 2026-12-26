package io.github.ivandietta.tengwarminimal.core.platform.time

import android.app.Application
import android.content.Intent
import android.os.Looper
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.ZoneId
import java.util.TimeZone
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class AndroidDeviceClockTest {
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val clock = AndroidDeviceClock(application)
    private val timeFormatUri = Settings.System.getUriFor(Settings.System.TIME_12_24)
    private val changes = mutableListOf<Unit>()
    private lateinit var defaultZone: TimeZone

    @Before
    fun setUp() {
        defaultZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(defaultZone)
    }

    @Test
    fun changes_timeSet_emits() = runTest {
        collectChanges()

        sendBroadcast(Intent(Intent.ACTION_TIME_CHANGED))

        assertEquals(1, changes.size)
    }

    @Test
    fun changes_timeZoneChanges_emits() = runTest {
        collectChanges()

        sendBroadcast(Intent(Intent.ACTION_TIMEZONE_CHANGED))

        assertEquals(1, changes.size)
    }

    @Test
    fun changes_languageChanges_emits() = runTest {
        collectChanges()

        sendBroadcast(Intent(Intent.ACTION_LOCALE_CHANGED))

        assertEquals(1, changes.size)
    }

    @Test
    fun changes_24HourSettingChanges_emits() = runTest {
        collectChanges()

        // The system's settings provider notifies the observers of a setting's URI.
        application.contentResolver.notifyChange(timeFormatUri, null)

        assertEquals(1, changes.size)
    }

    @Test
    fun changes_collectionStops_stopsListening() = runTest {
        val collection = collectChanges()
        assertTrue(isListening())

        collection.cancel()

        assertFalse(isListening())
    }

    @Test
    fun zone_timeZoneBroadcast_followsTheBroadcastsZone() = runTest {
        collectChanges()

        // The process's default zone is still UTC, as it can be when the broadcast arrives.
        sendBroadcast(timeZoneChanged("Asia/Tokyo"))

        assertEquals(ZoneId.of("Asia/Tokyo"), clock.zone())
    }

    @Test
    fun zone_collectionStops_followsTheDefaultZone() = runTest {
        val collection = collectChanges()
        sendBroadcast(timeZoneChanged("Asia/Tokyo"))

        collection.cancel()

        assertEquals(ZoneId.of("UTC"), clock.zone())
    }

    @Test
    fun zone_broadcastOfAnUnknownZone_followsTheDefaultZone() = runTest {
        collectChanges()

        sendBroadcast(timeZoneChanged("Nowhere/Unknown"))

        assertEquals(ZoneId.of("UTC"), clock.zone())
    }

    /** Collects the clock's changes into [changes] until the test ends or the job is cancelled. */
    private fun TestScope.collectChanges(): Job =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            clock.changes.collect { changes += it }
        }

    /** Sends [intent] as the system would, and delivers it to the registered receivers. */
    private fun sendBroadcast(intent: Intent) {
        application.sendBroadcast(intent)
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun timeZoneChanged(zoneId: String) =
        Intent(Intent.ACTION_TIMEZONE_CHANGED).putExtra(Intent.EXTRA_TIMEZONE, zoneId)

    /** Whether the clock's receiver or its observer of the 24-hour setting is registered. */
    private fun isListening(): Boolean {
        val receivers = shadowOf(application).registeredReceivers
        val observers = shadowOf(application.contentResolver).getContentObservers(timeFormatUri)
        return receivers.any { it.intentFilter.hasAction(Intent.ACTION_TIMEZONE_CHANGED) } ||
            observers.isNotEmpty()
    }
}
