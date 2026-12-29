package io.github.ivandietta.tengwarminimal

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.home.HomeRoute

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // The intent that created the activity decides: as the home app, the same activity also
        // receives the intent of its icon, in onNewIntent.
        val isHomeApp = intent.hasCategory(Intent.CATEGORY_HOME)
        setContent {
            TengwarMinimalTheme {
                BackHandler(enabled = isHomeApp) {
                    // Home is the first screen: there is nothing to go back to.
                }
                HomeRoute()
            }
        }
    }
}
