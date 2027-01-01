package io.github.ivandietta.tengwarminimal.allapps

import android.icu.text.Collator
import android.icu.text.RuleBasedCollator
import android.icu.text.SearchIterator
import android.icu.text.StringSearch
import android.icu.util.ULocale
import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApp
import java.text.StringCharacterIterator

/**
 * The apps with [query] in their name, whatever its case, accents, spaces and punctuation: first
 * the names that start with it, then the ones where a word does, and then the rest, each in the
 * order they had. Null when [query] has nothing to search for, such as a lone space.
 */
internal fun List<InstalledApp>.search(query: String): List<InstalledApp>? {
    if (query.isBlank() || nameCollator.compare(query, "") == 0) return null
    // One search for every name: most of the cost is in creating it.
    val search = StringSearch(query, StringCharacterIterator(query), nameCollator)
    return mapNotNull { app -> search.bestPlaceIn(app.label)?.let { place -> app to place } }
        .sortedBy { (_, place) -> place }
        .map { (app, _) -> app }
}

/** Where in a name a match starts, from the best place to the worst. */
private enum class MatchPlace { NAME_START, WORD_START, INSIDE_A_WORD }

private fun StringSearch.bestPlaceIn(name: String): MatchPlace? {
    target = StringCharacterIterator(name)
    return generateSequence(first()) { next() }
        .takeWhile { it != SearchIterator.DONE }
        .minOfOrNull { start -> matchPlace(before = name.take(start)) }
}

private fun matchPlace(before: String): MatchPlace = when {
    before.none(Char::isLetterOrDigit) -> MatchPlace.NAME_START
    !before.last().isLetterOrDigit() -> MatchPlace.WORD_START
    else -> MatchPlace.INSIDE_A_WORD
}

/**
 * Compares names by their letters, digits and symbols alone. It is the same for every language, so
 * that "espana" finds "España" in Spanish too, where the ñ is a letter of its own. It is lazy so
 * that only a search creates it, off the main thread, and not the list when it opens.
 */
private val nameCollator by lazy {
    (Collator.getInstance(ULocale.ROOT) as RuleBasedCollator).apply {
        strength = Collator.PRIMARY
        decomposition = Collator.CANONICAL_DECOMPOSITION
        isAlternateHandlingShifted = true
        // Only a frozen collator can be used from several threads at once.
        freeze()
    }
}
