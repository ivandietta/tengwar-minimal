package io.github.ivandietta.tengwarminimal.core.platform.time

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.provider.Settings
import android.text.format.DateFormat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.DateTimeException
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/**
 * The [DeviceClock] of an Android device. It hears of changes the way Android's `TextClock` does:
 * the broadcasts for a time that is set and a time zone that changes, and the 24-hour setting in
 * [Settings.System]. A change of language can change the 24-hour format too, while the user keeps
 * the language's default.
 */
internal class AndroidDeviceClock @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : DeviceClock {
    /**
     * The zone that the latest time zone broadcast names, while [changes] is collected. Like
     * `TextClock`, the clock takes the new zone from the broadcast, so it doesn't depend on when
     * the process's default zone follows.
     */
    @Volatile
    private var broadcastZone: ZoneId? = null

    override fun now(): Instant = Instant.now()

    override fun zone(): ZoneId = broadcastZone ?: ZoneId.systemDefault()

    override fun is24HourFormat(): Boolean = DateFormat.is24HourFormat(context)

    override val changes: Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == Intent.ACTION_TIMEZONE_CHANGED) {
                    broadcastZone = intent.getStringExtra(EXTRA_TIME_ZONE)?.let(::zoneIdOrNull)
                }
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_LOCALE_CHANGED)
        }
        // Only the system sends these broadcasts, so the receiver stays closed to other apps.
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        val observer = object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        context.contentResolver.registerContentObserver(
            Settings.System.getUriFor(Settings.System.TIME_12_24),
            false,
            observer,
        )
        awaitClose {
            context.unregisterReceiver(receiver)
            context.contentResolver.unregisterContentObserver(observer)
            // With no receiver, a later change of zone goes unheard: the default zone follows it.
            broadcastZone = null
        }
    }.conflate()
}

/**
 * The extra of [Intent.ACTION_TIMEZONE_CHANGED] that holds the new zone's ID. Android 10 already
 * sends it, and its own `TextClock` reads it; API 30 names it `Intent.EXTRA_TIMEZONE`.
 */
private const val EXTRA_TIME_ZONE = "time-zone"

/**
 * The zone with this time zone ID, read as `TimeZone.toZoneId` reads one, or null when java.time
 * doesn't know it.
 */
private fun zoneIdOrNull(id: String): ZoneId? = try {
    ZoneId.of(id, ZoneId.SHORT_IDS)
} catch (_: DateTimeException) {
    null
}
