package io.github.ivandietta.tengwarminimal.allapps

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.core.platform.apps.AppId
import io.github.ivandietta.tengwarminimal.core.platform.apps.FakeInstalledApps
import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApp
import io.github.ivandietta.tengwarminimal.core.platform.apps.ProfileType
import io.github.ivandietta.tengwarminimal.core.platform.apps.installedApp
import io.github.ivandietta.tengwarminimal.keyboardOverride
import io.github.ivandietta.tengwarminimal.textLayoutResult
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    private var query by mutableStateOf("")
    private val opened = mutableListOf<AppId>()
    private val keyboard = FakeKeyboard()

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

    @Test
    fun search_typing_filtersTheListAndGoOpensTheFirstResult() {
        val calculator = installedApp("Calculadora")
        val camera = installedApp("Cámara")
        val installedApps = showWithItsViewModel(calculator, camera, installedApp("Reloj"))

        field().performTextInput("CA")
        row("Reloj").assertDoesNotExist()
        row("Calculadora").assertIsDisplayed()
        field().performTextInput("m")
        row("Calculadora").assertDoesNotExist()
        field().performImeAction()

        composeRule.runOnIdle { assertEquals(listOf(camera.id), installedApps.opened) }
    }

    @Test
    fun search_results_goUpFromTheFieldWithTheBestNextToIt() {
        query = "ca"
        show(installedApp("Calculator"), installedApp("Camera"), installedApp("Clock"))

        val tops = listOf(row("Clock"), row("Camera"), row("Calculator"), field())
            .map { it.fetchSemanticsNode().boundsInRoot.top }

        assertEquals(tops.sorted(), tops)
        val gap = field().getUnclippedBoundsInRoot().top -
            row("Calculator").getUnclippedBoundsInRoot().bottom
        assertEquals(8.dp, gap)
    }

    @Test
    fun search_betterMatchInstalled_showsNextToTheField() {
        query = "a"
        show(*manyApps())

        apps = listOf(installedApp("Abacus")) + apps

        row("Abacus").assertIsDisplayed()
    }

    @Test
    fun search_changedAfterScrolling_startsFromItsBestMatch() {
        query = "a"
        show(*manyApps())
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(20)
        row("App 0").assertDoesNotExist()

        query = "ap"

        row("App 0").assertIsDisplayed()
    }

    @Test
    fun search_fewerResults_tellsTalkBackHowManyAreLeft() {
        query = "c"
        show(installedApp("Calculator"), installedApp("Camera"), installedApp("Clock"))

        query = "ca"
        apps = apps.take(2)

        val list = composeRule.onNode(hasScrollToIndexAction()).fetchSemanticsNode()
        assertEquals(2, list.config[SemanticsProperties.CollectionInfo].rowCount)
    }

    @Test
    fun search_noMatch_saysSo() {
        query = "zq"
        show()

        composeRule.onNodeWithText("No apps found").assertIsDisplayed()
    }

    @Test
    fun list_appsNotReadYet_doesNotSayThatThereAreNone() {
        show()

        composeRule.onNodeWithText("No apps found").assertDoesNotExist()
    }

    @Test
    fun clear_tap_showsEveryAppAndOpensTheKeyboard() {
        showWithItsViewModel(installedApp("Calculator"), installedApp("Clock"))
        field().performTextInput("cal")
        row("Clock").assertDoesNotExist()
        keyboard.isOpen = false // As after Back, which leaves the focus in the field.

        composeRule.onNodeWithContentDescription("Clear search")
            .assertTouchHeightIsEqualTo(48.dp)
            .performClick()

        row("Clock").assertIsDisplayed()
        field().assertIsFocused()
        assertTrue(keyboard.isOpen)
        composeRule.onNodeWithContentDescription("Clear search").assertDoesNotExist()
    }

    @Test
    fun field_screenOpens_hasTheFocusAndItsHint() {
        show(installedApp("Calculator"))

        field()
            .assertIsFocused()
            .assertHeightIsAtLeast(56.dp)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.HintText, "Search apps"))
    }

    // In the next two, the field keeps the focus: without it, the keyboard could change its layout
    // and cover the field while it closes.
    @Test
    fun keyboard_listScrolls_closes() {
        show(*manyApps())
        keyboard.isOpen = true

        composeRule.onNode(hasScrollToIndexAction()).performTouchInput { swipeUp() }

        field().assertIsFocused()
        assertFalse(keyboard.isOpen)
    }

    @Test
    fun keyboard_userLeaves_closes() {
        val owner = object : LifecycleOwner {
            override val lifecycle = LifecycleRegistry(this)
        }
        owner.lifecycle.currentState = Lifecycle.State.RESUMED
        composeRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) { Screen() }
        }
        field().assertIsFocused()
        keyboard.isOpen = true

        composeRule.runOnUiThread { owner.lifecycle.currentState = Lifecycle.State.STARTED }

        field().assertIsFocused()
        assertFalse(keyboard.isOpen)
    }

    @Test
    fun field_keyboardOpens_staysAboveIt() {
        var height by mutableStateOf(0.dp)
        composeRule.setContent {
            DeviceConfigurationOverride(keyboardOverride(height)) { Screen() }
        }
        val bottom = field().getUnclippedBoundsInRoot().bottom

        height = 300.dp

        assertEquals(bottom - 300.dp, field().getUnclippedBoundsInRoot().bottom)
    }

    @Test
    @Config(qualifiers = "+w320dp-h640dp", fontScale = 2f)
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun field_largestFontOnTheNarrowestScreen_fitsItsHint() {
        show()

        val hint = text("Search apps")
        val fieldHeight = field().fetchSemanticsNode().size.height
        assertEquals(1, hint.lineCount)
        assertTrue("$fieldHeight px for ${hint.size}", hint.size.height <= fieldHeight)
    }

    private fun manyApps() = Array(50) { installedApp("App $it") }

    /** Shows the screen with the apps [shown] as the results of [query], or as every app. */
    private fun show(vararg shown: InstalledApp) {
        apps = shown.toList()
        composeRule.setContent { Screen() }
    }

    @Composable
    private fun Screen() {
        WithTheFakeKeyboard {
            AllAppsScreen(
                uiState = AllAppsUiState(apps, query),
                query = remember { TextFieldState(query) },
                onOpenApp = { opened += it },
                onOpenBestMatch = {},
            )
        }
    }

    @Composable
    private fun WithTheFakeKeyboard(content: @Composable () -> Unit) {
        TengwarMinimalTheme {
            CompositionLocalProvider(
                LocalSoftwareKeyboardController provides keyboard,
                content = content,
            )
        }
    }

    private fun showWithItsViewModel(vararg shown: InstalledApp): FakeInstalledApps {
        val installedApps = FakeInstalledApps(shown.toList())
        val viewModel = AllAppsViewModel(installedApps, SavedStateHandle(), Dispatchers.Main)
        composeRule.setContent {
            WithTheFakeKeyboard { AllAppsRoute(viewModel = viewModel) }
        }
        return installedApps
    }

    private fun field(): SemanticsNodeInteraction = composeRule.onNode(hasSetTextAction())

    private fun row(name: String): SemanticsNodeInteraction = composeRule.onNodeWithText(name)

    private fun text(text: String): TextLayoutResult =
        composeRule.onNodeWithText(text, useUnmergedTree = true).textLayoutResult()
}

/** In place of the phone's keyboard, which Robolectric doesn't have. */
private class FakeKeyboard : SoftwareKeyboardController {
    var isOpen = false

    override fun show() {
        isOpen = true
    }

    override fun hide() {
        isOpen = false
    }
}
