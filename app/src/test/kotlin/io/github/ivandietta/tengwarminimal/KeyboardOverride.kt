package io.github.ivandietta.tengwarminimal

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.WindowInsets
import androidx.compose.ui.unit.Dp
import androidx.core.graphics.Insets
import androidx.core.view.WindowInsetsCompat

/** Insets as if the phone's keyboard were open, with this [height]. */
fun keyboardOverride(height: Dp) = DeviceConfigurationOverride { contentUnderTest ->
    val bottom = with(LocalDensity.current) { height.roundToPx() }
    val insets = WindowInsetsCompat.Builder()
        .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, bottom))
        .build()
    DeviceConfigurationOverride(
        override = DeviceConfigurationOverride.WindowInsets(insets),
        content = contentUnderTest,
    )
}
