package io.github.ivandietta.tengwarminimal

import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.getSystemService
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.savedstate.serialization.saved
import dagger.hilt.android.AndroidEntryPoint
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.navigation.HomeKey
import io.github.ivandietta.tengwarminimal.navigation.Navigator
import io.github.ivandietta.tengwarminimal.navigation.TengwarNavDisplay
import io.github.ivandietta.tengwarminimal.navigation.coreScreens

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var isHomeApp by mutableStateOf(false)

    /** Whether this activity is what the user is looking at, or was until a moment ago. */
    private var isInFront = false

    /** Saved with the activity, so the screens stay open when Android creates it again. */
    private val backStack by saved(NavBackStackSerializer(NavKeySerializer<NavKey>())) {
        NavBackStack(HomeKey)
    }
    private val navigator by lazy { Navigator(backStack) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TengwarMinimalTheme {
                BackHandler(enabled = isHomeApp && navigator.backStack.size == 1) {
                    // Home is the first screen: there is nothing to go back to.
                }
                TengwarNavDisplay(
                    navigator = navigator,
                    screens = entryProvider { coreScreens(navigator) },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Pressing Home, or choosing Tengwar as the home app, sends this intent.
        if (intent.hasCategory(Intent.CATEGORY_HOME)) navigator.returnToHome(isLooking = isInFront)
    }

    override fun onResume() {
        super.onResume()
        isInFront = true
        // Every time, since the user can choose another home app while this activity stays alive.
        isHomeApp = getSystemService<RoleManager>()?.isRoleHeld(RoleManager.ROLE_HOME) == true
    }

    override fun onStop() {
        isInFront = false
        super.onStop()
    }
}
