package io.github.ivandietta.tengwarminimal.allapps

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.core.platform.apps.AppId
import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApp
import io.github.ivandietta.tengwarminimal.core.platform.apps.ProfileType
import io.github.ivandietta.tengwarminimal.core.platform.apps.installedApp
import io.github.ivandietta.tengwarminimal.textLayoutResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en-rUS")
class AllAppsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var apps by mutableStateOf(emptyList<InstalledApp>())
    private val opened = mutableListOf<AppId>()

    @Test
    fun list_apps_showsThemInTheOrderGiven() {
        show(installedApp("Calculator"), installedApp("Camera"), installedApp("Clock"))

        val tops = listOf("Calculator", "Camera", "Clock").map { row(it).fetchSemanticsNode() }
            .map { it.boundsInRoot.top }

        assertEquals(tops.sorted(), tops)
        composeRule.onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "All apps"))
            .assertIsDisplayed()
    }

    @Test
    fun row_appOfAnotherProfile_showsItsTag() {
        show(
            installedApp("Calendar"),
            installedApp("Camera", ProfileType.CLONE),
            installedApp("Clock", ProfileType.WORK),
        )

        // A row merges its texts: the name, and then the tag.
        row("Calendar").assertTextEquals("Calendar")
        row("Camera").assertTextEquals("Camera", "Clone")
        row("Clock").assertTextEquals("Clock", "Work")
    }

    @Test
    fun row_tap_opensThatApp() {
        val personal = installedApp("Calendar")
        val work = installedApp("Calendar", ProfileType.WORK)
        show(personal, work)

        composeRule.onNode(hasText("Calendar") and hasText("Work")).performClick()

        assertEquals(listOf(work.id), opened)
    }

    @Test
    fun row_height_isAtLeast48Dp() {
        show(installedApp("Calendar"))

        row("Calendar").assertHeightIsAtLeast(48.dp)
    }

    @Test
    @Config(qualifiers = "+w320dp-h640dp", fontScale = 2f)
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun row_longNameInTheLargestFont_wrapsAndKeepsItsTagWhole() {
        // The largest font size, on the narrowest screen that a phone gets with the largest display
        // size. Text is measured for real only in Robolectric's native graphics.
        val name = "An app with a very long name"
        show(installedApp(name, ProfileType.WORK))

        val tag = composeRule.onNodeWithText("Work", useUnmergedTree = true)
        val tagEnd = with(tag.fetchSemanticsNode()) { positionInRoot.x + size.width }
        val rowEnd = row(name).fetchSemanticsNode().size.width
        assertTrue(text(name).lineCount > 1)
        assertEquals(1, text("Work").lineCount)
        assertTrue("The tag ends at $tagEnd px, and the row at $rowEnd px", tagEnd <= rowEnd)
    }

    @Test
    fun list_atTheTop_showsAnAppInstalledBeforeTheFirst() {
        show(*manyApps())

        apps = listOf(installedApp("Abacus")) + apps

        row("Abacus").assertIsDisplayed()
    }

    @Test
    fun list_scrolled_staysOnTheSameAppsWhenOneIsInstalledAbove() {
        show(*manyApps())
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(20)
        val top = row("App 20").fetchSemanticsNode().boundsInRoot.top

        apps = listOf(installedApp("Abacus")) + apps

        assertEquals(top, row("App 20").fetchSemanticsNode().boundsInRoot.top)
    }

    private fun manyApps() = Array(50) { installedApp("App $it") }

    private fun show(vararg shown: InstalledApp) {
        apps = shown.toList()
        composeRule.setContent {
            TengwarMinimalTheme {
                AllAppsScreen(AllAppsUiState(apps), onOpenApp = { opened += it })
            }
        }
    }

    private fun row(name: String): SemanticsNodeInteraction = composeRule.onNodeWithText(name)

    private fun text(text: String): TextLayoutResult =
        composeRule.onNodeWithText(text, useUnmergedTree = true).textLayoutResult()
}
