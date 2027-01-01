package io.github.ivandietta.tengwarminimal.allapps

import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.ivandietta.tengwarminimal.core.platform.apps.ProfileType
import io.github.ivandietta.tengwarminimal.core.platform.apps.installedApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

/** The search with Android's own ICU, which Robolectric runs on the JVM. */
@RunWith(AndroidJUnit4::class)
class AppSearchTest {
    @Test
    fun search_caseAndAccents_areIgnored() {
        assertEquals(listOf("Cámara"), search("cAMaRA", "Calendario", "Cámara"))
        assertEquals(listOf("Camara"), search("CÁMARA", "Calendario", "Camara"))
        assertEquals(listOf("España Móvil"), search("espana movil", "España Móvil", "Espacio"))
    }

    @Test
    fun search_accentsAsSeparateCharacters_areIgnored() {
        assertEquals(listOf("Ca\u0301mara"), search("cámara", "Ca\u0301mara"))
        assertEquals(listOf("Cámara"), search("ca\u0301mara", "Cámara"))
    }

    @Test
    fun search_lettersThatAreNotAnAccentedOne_matchTheirUsualSpelling() {
        assertEquals(listOf("Straße"), search("strasse", "Straße"))
        assertEquals(listOf("Łódź"), search("lodz", "Łódź"))
        assertEquals(listOf("Ærø"), search("aero", "Ærø"))
    }

    @Test
    fun search_turkishDotlessI_isAnI() {
        listOf("isik", "ışık", "IŞIK").forEach { query ->
            assertEquals(query, listOf("Işık", "IŞIK TV"), search(query, "Işık", "IŞIK TV"))
        }
    }

    @Test
    fun search_otherScripts_findTheNameFromItsFirstLetter() {
        val names = listOf("微信", "写真", "カメラ", "카메라", "ไลน์", "कैमरा", "كاميرا", "מצלמה", "Камера")
        names.forEach { name ->
            (1..name.length).forEach { length ->
                assertEquals(listOf(name), search(name.take(length), "Camera", name))
            }
        }
    }

    @Test
    fun search_twoScriptsInAName_bothCount() {
        assertEquals(listOf("QQ音乐"), search("qq音", "QQ", "QQ音乐"))
    }

    @Test
    fun search_spacesAndPunctuation_areIgnored() {
        assertEquals(listOf("Wi-Fi Analyzer"), search("wifi", "Wi-Fi Analyzer"))
        assertEquals(listOf("WiFi Map"), search("wi-fi map", "WiFi Map"))
        assertEquals(listOf("Google Play Store"), search("playstore", "Google Play Store"))
        assertEquals(listOf("L’Équipe"), search("l'equipe", "L’Équipe"))
    }

    @Test
    fun search_symbols_count() {
        assertEquals(listOf("Disney+"), search("+", "Disney", "Disney+"))
    }

    @Test
    fun search_matches_goFromTheStartOfTheNameToTheInsideOfAWord() {
        assertEquals(
            listOf("Maps", "Google Maps", "Wi-Map", "Email", "Gmail"),
            search("ma", "Email", "Gmail", "Google Maps", "Maps", "Wi-Map"),
        )
    }

    @Test
    fun search_severalMatchesInAName_countTheBest() {
        // "ca" is inside "Mercado", and then it starts "Cabify".
        assertEquals(
            listOf("Mercado Cabify", "Bacana"),
            search("ca", "Bacana", "Mercado Cabify"),
        )
    }

    @Test
    fun search_nameAfterASign_countsAsTheStart() {
        assertEquals(
            listOf("(Not Boring) Weather", "Do Not Disturb"),
            search("not", "Do Not Disturb", "(Not Boring) Weather"),
        )
        // Some names start with an invisible mark of the direction of the text.
        assertEquals(
            listOf("\u200EWhatsApp", "Say Whats"),
            search("whats", "Say Whats", "\u200EWhatsApp"),
        )
    }

    @Test
    fun search_insideAWordWithMarksOrRareLetters_comesAfterAWordStart() {
        // What comes before the match is a vowel sign, an accent and a letter of two characters.
        assertEquals(listOf("गूगल मैप", "कैमरा"), search("म", "कैमरा", "गूगल मैप"))
        assertEquals(listOf("La Mara", "Ca\u0301mara"), search("mara", "Ca\u0301mara", "La Mara"))
        assertEquals(listOf("My Old Maps", "𝗕𝗼𝗹𝗱"), search("old", "𝗕𝗼𝗹𝗱", "My Old Maps"))
    }

    @Test
    fun search_nameWithoutLetters_isNotFound() {
        assertEquals(listOf("Maps"), search("m", "…", "Maps"))
    }

    @Test
    fun search_sameNameInTwoProfiles_keepsTheirOrder() {
        val personal = installedApp("Calendar")
        val work = installedApp("Calendar", ProfileType.WORK)

        assertEquals(listOf(personal, work), listOf(personal, work).search("cal"))
    }

    @Test
    fun search_noMatch_isEmpty() {
        assertEquals(emptyList<String>(), search("zq", "Calendar", "Camera"))
    }

    @Test
    fun search_nothingToSearchFor_isNull() {
        listOf("", " ", "-", " . ").forEach { query ->
            assertNull("\"$query\"", listOf(installedApp("Wi-Fi")).search(query))
        }
    }

    /** The names that [query] finds among [names], in order. */
    private fun search(query: String, vararg names: String): List<String>? =
        names.map { installedApp(it) }.search(query)?.map { it.label }
}
