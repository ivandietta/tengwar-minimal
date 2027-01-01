package io.github.ivandietta.tengwarminimal.allapps

import android.icu.text.Collator
import android.icu.text.RuleBasedCollator
import android.icu.text.SearchIterator
import android.icu.text.StringSearch
import android.icu.util.ULocale
import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApp
import java.text.StringCharacterIterator

/**
 * The apps that [query] finds, in the order of the design spec (section 4.2), or null when it has
 * nothing to search for, such as a lone space.
 */
internal fun List<InstalledApp>.search(query: String): List<InstalledApp>? {
    val text = query.words().joinToString("")
    if (text.isEmpty() || nameCollator.compare(text, "") == 0) return null
    // One search for every name: most of the cost is in creating it.
    val search = StringSearch(text, StringCharacterIterator(text), nameCollator)
    return mapNotNull { app -> search.bestPlaceIn(app.label)?.let { place -> app to place } }
        .sortedBy { (_, place) -> place }
        .map { (app, _) -> app }
}

/** Where in a name a match starts, from the best place to the worst. */
private enum class MatchPlace { NAME_START, WORD_START, INSIDE_A_WORD }

private fun StringSearch.bestPlaceIn(name: String): MatchPlace? {
    val words = name.words()
    val text = words.joinToString("")
    // ICU throws when there is no text to search in.
    if (text.isEmpty()) return null
    target = StringCharacterIterator(text)
    val wordStarts = words.runningFold(0) { start, word -> start + word.length }
    return generateSequence(first()) { next() }
        .takeWhile { it != SearchIterator.DONE }
        .minOfOrNull { start ->
            when (start) {
                0 -> MatchPlace.NAME_START
                in wordStarts -> MatchPlace.WORD_START
                else -> MatchPlace.INSIDE_A_WORD
            }
        }
}

/**
 * What a search compares of a name or a query. ICU can leave out spaces and punctuation by itself,
 * but then it leaves out every Chinese character too. And it takes the Turkish ı for a letter other
 * than i, so "ışık" would not find "IŞIK".
 */
private fun String.words(): List<String> = replace('ı', 'i').split(SEPARATORS)

/** Spaces, punctuation and invisible characters, such as a mark of the direction of the text. */
private val SEPARATORS = Regex("""[\p{P}\p{Z}\p{Cc}\p{Cf}]+""")

/**
 * ICU's own collation for searches, without accents or case. It is the same for every language, so
 * that "espana" finds "España" in Spanish too, where the ñ is a letter of its own. It is lazy so
 * that only a search creates it, off the main thread, and not the list when it opens.
 */
private val nameCollator by lazy {
    (Collator.getInstance(ULocale.forLanguageTag("und-u-co-search")) as RuleBasedCollator).apply {
        strength = Collator.PRIMARY
        decomposition = Collator.CANONICAL_DECOMPOSITION
        // Only a frozen collator can be used from several threads at once.
        freeze()
    }
}
