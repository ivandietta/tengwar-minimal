package io.github.ivandietta.tengwarminimal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.ivandietta.tengwarminimal.home.HomeScreen
import io.github.ivandietta.tengwarminimal.ui.theme.TengwarMinimalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TengwarMinimalTheme {
                HomeScreen()
            }
        }
    }
}
