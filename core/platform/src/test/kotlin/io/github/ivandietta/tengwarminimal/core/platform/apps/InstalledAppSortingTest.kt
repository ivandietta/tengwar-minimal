package io.github.ivandietta.tengwarminimal.core.platform.apps

import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InstalledAppSortingTest {
    @Test
    fun sortedByLabel_capitalsAndAccents_sortAsTheirLetter() {
        assertEquals(
            listOf("42 things", "Ábaco", "abacus", "Éclair", "editor", "zebra", "Zulu"),
            sort("Zulu", "editor", "abacus", "zebra", "42 things", "Éclair", "Ábaco"),
        )
    }

    @Test
    fun sortedByLabel_language_setsTheOrder() {
        // In Spanish, ñ is a letter of its own, after n. In English, it is an n with an accent.
        assertEquals(listOf("Nube", "Ñandú", "Oso"), sort("Ñandú", "Oso", "Nube", locale = SPANISH))
        assertEquals(listOf("Ñandú", "Nube", "Oso"), sort("Oso", "Nube", "Ñandú"))
    }

    @Test
    fun sortedByLabel_sameName_goesByProfileType() {
        val personal = installedApp("Calendar", ProfileType.PERSONAL)
        val clone = installedApp("Calendar", ProfileType.CLONE)
        val work = installedApp("Calendar", ProfileType.WORK)

        assertEquals(
            listOf(personal, clone, work),
            listOf(work, clone, personal).sortedByLabel(Locale.US),
        )
    }

    @Test
    fun sortedByLabel_sameNameOfTwoPackages_keepsOneOrder() {
        val first = installedApp("Notes")
        val second = first.copy(id = first.id.copy(packageName = "org.example.notes.other"))

        assertEquals(listOf(first, second), listOf(second, first).sortedByLabel(Locale.US))
        assertEquals(listOf(first, second), listOf(first, second).sortedByLabel(Locale.US))
    }

    private fun sort(vararg labels: String, locale: Locale = Locale.US): List<String> =
        labels.map { installedApp(it) }.sortedByLabel(locale).map { it.label }

    private companion object {
        val SPANISH: Locale = Locale.forLanguageTag("es")
    }
}
