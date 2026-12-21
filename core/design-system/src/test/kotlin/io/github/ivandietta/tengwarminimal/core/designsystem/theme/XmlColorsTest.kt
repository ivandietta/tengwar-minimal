package io.github.ivandietta.tengwarminimal.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import java.io.File
import java.util.Locale
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/**
 * The colors in `res/values/colors.xml` and `res/values-night/colors.xml`, which the window theme
 * and the splash screen use, are the same as their roles in [LightColors] and [DarkColors].
 */
class XmlColorsTest {
    @Test
    fun lightXmlColors_matchLightPalette() {
        assertEquals(expectedXmlColors(LightColors), readXmlColors("values"))
    }

    @Test
    fun darkXmlColors_matchDarkPalette() {
        assertEquals(expectedXmlColors(DarkColors), readXmlColors("values-night"))
    }
}

private fun expectedXmlColors(colors: TengwarColors): Map<String, String> = mapOf(
    "tengwar_background" to colors.background.toHex(),
    "tengwar_on_background" to colors.onBackground.toHex(),
)

/** The colors of one resource folder of this module, by name. Gradle runs tests in the module. */
private fun readXmlColors(folder: String): Map<String, String> {
    val file = File("src/main/res/$folder/colors.xml")
    assertTrue("${file.absolutePath} not found", file.isFile)
    // Hardened as the permission check's parser is: no DOCTYPE, no external entities.
    val colors = DocumentBuilderFactory.newInstance()
        .apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }
        .newDocumentBuilder()
        .parse(file)
        .getElementsByTagName("color")
    return (0 until colors.length)
        .map { index -> colors.item(index) as Element }
        .associate { color -> color.getAttribute("name") to color.textContent.trim().uppercase() }
}

private fun Color.toHex(): String = String.format(Locale.ROOT, "#%06X", toArgb() and 0xFFFFFF)
