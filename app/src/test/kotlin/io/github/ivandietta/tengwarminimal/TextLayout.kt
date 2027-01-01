package io.github.ivandietta.tengwarminimal

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertTrue

/** How this node's text is laid out, such as on how many lines. */
fun SemanticsNodeInteraction.textLayoutResult(): TextLayoutResult {
    val results = mutableListOf<TextLayoutResult>()
    val getTextLayoutResult = fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult]
    assertTrue(getTextLayoutResult.action?.invoke(results) == true)
    return results.single()
}
