package io.github.ivandietta.tengwarminimal.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

// Every style of the type scale, light and dark. The sample text is for the preview only and
// never reaches users.
@PreviewLightDark
@Composable
private fun TypeScalePreview() {
    TengwarMinimalTheme {
        val type = TengwarMinimalTheme.typography
        val colors = TengwarMinimalTheme.colors
        val styles: List<Pair<String, TextStyle>> = listOf(
            "12:45" to type.clock,
            "date: Monday, 21 December" to type.date,
            "cardLabel: Screen time" to type.cardLabel,
            "cardValue: 1 h 52 m" to type.cardValue,
            "cardTitle: Today" to type.cardTitle,
            "habitLabel: Read" to type.habitLabel,
            "pinnedApp: Messages" to type.pinnedApp,
            "hint: Swipe up for apps" to type.hint,
            "screenTitle: Settings" to type.screenTitle,
            "body: Default home app" to type.body,
            "supporting: 5 of 5" to type.supporting,
            "onboardingTitle: Welcome" to type.onboardingTitle,
            "appListItem: Calendar" to type.appListItem,
            "tag: Work" to type.tag,
        )
        Column(
            modifier = Modifier
                .background(colors.background)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            styles.forEach { [sample, style] ->
                Text(text = sample, style = style, color = colors.onBackground)
            }
            Text(text = "disabled: Open anyway in 3 s", style = type.body, color = colors.disabled)
            Text(text = "muted: Tuesday, 22 December", style = type.date, color = colors.muted)
        }
    }
}
