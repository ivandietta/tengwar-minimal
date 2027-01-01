package io.github.ivandietta.tengwarminimal.core.designsystem.icon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme

// Every UI icon, light and dark, in the text color and, for the pause mark, in muted as Home shows
// it. Previews carry no content descriptions: they never reach users.
@PreviewLightDark
@Composable
private fun TengwarIconsPreview() {
    TengwarMinimalTheme {
        val colors = TengwarMinimalTheme.colors
        Row(
            modifier = Modifier
                .background(colors.background)
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                TengwarIcons.back,
                TengwarIcons.add,
                TengwarIcons.clear,
                TengwarIcons.arrowUp,
                TengwarIcons.arrowRight,
                TengwarIcons.chevronRight,
            ).forEach { icon ->
                Icon(painter = icon, contentDescription = null, tint = colors.onBackground)
            }
            Icon(
                painter = TengwarIcons.pauseMark,
                contentDescription = null,
                tint = colors.muted,
            )
        }
    }
}
