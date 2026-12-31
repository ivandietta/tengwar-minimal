package io.github.ivandietta.tengwarminimal.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme

/** A hint at one of Home's gestures (design spec, section 3). A tap does the same as the gesture. */
@Composable
internal fun GestureHint(
    text: String,
    arrow: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = TengwarMinimalTheme.colors.muted
    Row(
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painter = arrow, contentDescription = null, tint = color)
        Text(text = text, color = color, style = TengwarMinimalTheme.typography.hint)
    }
}
