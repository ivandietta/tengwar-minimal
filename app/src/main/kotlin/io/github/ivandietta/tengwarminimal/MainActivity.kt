package io.github.ivandietta.tengwarminimal

import android.app.role.RoleManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.getSystemService
import dagger.hilt.android.AndroidEntryPoint
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.home.HomeRoute

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var isHomeApp by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TengwarMinimalTheme {
                BackHandler(enabled = isHomeApp) {
                    // Home is the first screen: there is nothing to go back to.
                }
                HomeRoute()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Every time, since the user can choose another home app while this activity stays alive.
        isHomeApp = getSystemService<RoleManager>()?.isRoleHeld(RoleManager.ROLE_HOME) == true
    }
}
