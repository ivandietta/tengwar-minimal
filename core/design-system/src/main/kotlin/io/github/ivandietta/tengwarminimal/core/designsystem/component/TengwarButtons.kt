package io.github.ivandietta.tengwarminimal.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme

/**
 * The primary button of the design spec (sections 2.3 and 3): a pill at least 56 dp tall, filled
 * with `onBackground`. Screens use it instead of Material's `Button`, whose disabled colors fall
 * below the spec's contrast rule for disabled text.
 */
@Composable
fun TengwarButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = TengwarMinimalTheme.colors
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.onBackground,
            contentColor = colors.background,
            disabledContainerColor = colors.groupSurface,
            disabledContentColor = colors.disabled,
        ),
        content = content,
    )
}

/**
 * The secondary button of the design spec (section 3): text only, in `onBackground`. Screens use
 * it instead of Material's `TextButton`, for the same reason as [TengwarButton].
 */
@Composable
fun TengwarTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = TengwarMinimalTheme.colors
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.textButtonColors(
            contentColor = colors.onBackground,
            disabledContentColor = colors.disabled,
        ),
        content = content,
    )
}

// Both buttons, enabled and disabled, light and dark. The labels are for the preview only and
// never reach users.
@PreviewLightDark
@Composable
private fun TengwarButtonsPreview() {
    TengwarMinimalTheme {
        Column(
            modifier = Modifier
                .background(TengwarMinimalTheme.colors.background)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TengwarButton(onClick = {}) { Text("Go back") }
            TengwarButton(onClick = {}, enabled = false) { Text("Continue") }
            TengwarTextButton(onClick = {}) { Text("Open anyway") }
            TengwarTextButton(onClick = {}, enabled = false) { Text("Open anyway in 3 s") }
        }
    }
}
