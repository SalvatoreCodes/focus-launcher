package com.salvatorecodes.focuslauncher.data

import java.text.Normalizer
import java.util.Locale

data class SearchableItem<T>(
    val item: T,
    val label: String,
)

object AppSearchFilter {

    private val combiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")

    private data class ScoredMatch<T>(
        val item: T,
        val tier: Int,
        val position: Int,
        val normalizedLabel: String,
        val rawLabel: String,
    )

    private data class WordSlice(
        val word: String,
        val startIndex: Int,
    )

    fun <T> filterAndRank(
        items: List<SearchableItem<T>>,
        rawQuery: String,
    ): List<T> {
        val normalizedQuery = normalizeText(rawQuery).trim()
        if (normalizedQuery.isEmpty()) {
            return items
                .sortedWith(
                    compareBy<SearchableItem<T>> { normalizeText(it.label) }
                        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label },
                )
                .map { it.item }
        }

        val matches = ArrayList<ScoredMatch<T>>(items.size)
        for (entry in items) {
            val stripped = stripDiacritics(entry.label)
            val normalizedLabel = stripped.lowercase(Locale.ROOT)
            val score = scoreMatch(
                strippedOriginal = stripped,
                normalizedLabel = normalizedLabel,
                query = normalizedQuery,
            ) ?: continue
            matches += ScoredMatch(
                item = entry.item,
                tier = score.first,
                position = score.second,
                normalizedLabel = normalizedLabel,
                rawLabel = entry.label,
            )
        }

        return matches
            .sortedWith(
                compareBy<ScoredMatch<T>> { it.tier }
                    .thenBy { it.position }
                    .thenBy { it.normalizedLabel }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.rawLabel },
            )
            .map { it.item }
    }

    fun indexLetterFor(label: String): Char {
        val normalized = normalizeText(label).trimStart()
        val first = normalized.firstOrNull() ?: return '#'
        val upper = first.uppercaseChar()
        return if (upper in 'A'..'Z') upper else '#'
    }

    fun <T> buildAlphabeticalSections(items: List<Pair<String, T>>): Map<Char, Int> {
        val sections = LinkedHashMap<Char, Int>()
        items.forEachIndexed { index, pair ->
            val letter = indexLetterFor(pair.first)
            sections.putIfAbsent(letter, index)
        }
        return sections
    }

    private fun scoreMatch(
        strippedOriginal: String,
        normalizedLabel: String,
        query: String,
    ): Pair<Int, Int>? {
        if (normalizedLabel == query) {
            return 1 to 0
        }
        if (normalizedLabel.startsWith(query)) {
            return 2 to 0
        }

        val words = extractWords(strippedOriginal)
        for (slice in words) {
            if (slice.word.startsWith(query)) {
                return 3 to slice.startIndex
            }
        }

        if (query.length >= 2 && !query.contains(' ')) {
            val initials = buildString(words.size) {
                for (slice in words) {
                    slice.word.firstOrNull()?.let { append(it) }
                }
            }
            val acronymIdx = initials.indexOf(query)
            if (acronymIdx >= 0) {
                val startPos = words.getOrNull(acronymIdx)?.startIndex ?: acronymIdx
                return 4 to startPos
            }
        }

        val containsIdx = normalizedLabel.indexOf(query)
        if (containsIdx >= 0) {
            return 5 to containsIdx
        }

        return null
    }

    private fun extractWords(strippedOriginal: String): List<WordSlice> {
        val slices = mutableListOf<WordSlice>()
        var wordStart = -1
        for (i in strippedOriginal.indices) {
            val ch = strippedOriginal[i]
            if (!ch.isLetterOrDigit()) {
                if (wordStart >= 0) {
                    slices += WordSlice(
                        word = strippedOriginal.substring(wordStart, i).lowercase(Locale.ROOT),
                        startIndex = wordStart,
                    )
                    wordStart = -1
                }
                continue
            }

            if (wordStart < 0) {
                wordStart = i
                continue
            }

            val prev = strippedOriginal[i - 1]
            val isCamelBoundary = prev.isLowerCase() && ch.isUpperCase()
            val isDigitBoundary = prev.isDigit() != ch.isDigit()
            if (isCamelBoundary || isDigitBoundary) {
                slices += WordSlice(
                    word = strippedOriginal.substring(wordStart, i).lowercase(Locale.ROOT),
                    startIndex = wordStart,
                )
                wordStart = i
            }
        }
        if (wordStart >= 0) {
            slices += WordSlice(
                word = strippedOriginal.substring(wordStart).lowercase(Locale.ROOT),
                startIndex = wordStart,
            )
        }
        return slices
    }

    private fun normalizeText(input: String): String =
        stripDiacritics(input).lowercase(Locale.ROOT)

    private fun stripDiacritics(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return combiningMarksRegex.replace(decomposed, "")
    }
}
