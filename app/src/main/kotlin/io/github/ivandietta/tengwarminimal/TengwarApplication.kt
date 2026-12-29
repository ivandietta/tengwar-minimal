package io.github.ivandietta.tengwarminimal

import android.app.Application
import android.os.StrictMode
import dagger.hilt.android.HiltAndroidApp

/** The app's [Application]. Hilt builds the app's dependency graph from here. */
@HiltAndroidApp
class TengwarApplication : Application() {
    override fun onCreate() {
        // Before super.onCreate(), where Hilt starts to build the graph.
        if (BuildConfig.DEBUG) logSlowCallsOnTheMainThread()
        super.onCreate()
    }

    /** Logs slow calls on the main thread, such as disk access, under the `StrictMode` tag. */
    private fun logSlowCallsOnTheMainThread() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build(),
        )
    }
}
