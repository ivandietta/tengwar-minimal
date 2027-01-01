package io.github.ivandietta.tengwarminimal.core.designsystem.icon

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import io.github.ivandietta.tengwarminimal.core.designsystem.R

/**
 * The app's own UI icons (design spec, section 1): monochrome line glyphs, drawn as vector
 * drawables. Show them with Material's `Icon`, which tints them with the content color. The ones
 * that point to a side mirror themselves in right-to-left layouts.
 */
object TengwarIcons {
    val back: Painter
        @Composable get() = painterResource(R.drawable.ic_back)

    val add: Painter
        @Composable get() = painterResource(R.drawable.ic_add)

    val clear: Painter
        @Composable get() = painterResource(R.drawable.ic_clear)

    val arrowUp: Painter
        @Composable get() = painterResource(R.drawable.ic_arrow_up)

    val arrowRight: Painter
        @Composable get() = painterResource(R.drawable.ic_arrow_right)

    val chevronRight: Painter
        @Composable get() = painterResource(R.drawable.ic_chevron_right)

    /** 14 dp, unlike the others, which are 24 dp. */
    val pauseMark: Painter
        @Composable get() = painterResource(R.drawable.ic_pause_mark)
}
