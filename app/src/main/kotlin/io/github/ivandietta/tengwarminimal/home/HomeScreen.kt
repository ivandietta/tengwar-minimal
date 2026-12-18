package io.github.ivandietta.tengwarminimal.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme

/**
 * The launcher's main page. Empty for now: the clock, the module cards and the pinned apps
 * arrive in M1 (design spec, section 4.1).
 */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    )
}

@Preview
@Composable
private fun HomeScreenPreview() {
    TengwarMinimalTheme {
        HomeScreen()
    }
}
