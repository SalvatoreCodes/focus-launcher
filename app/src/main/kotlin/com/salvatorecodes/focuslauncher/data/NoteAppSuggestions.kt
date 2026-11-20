package com.salvatorecodes.focuslauncher.data

import java.util.Locale

data class NoteCandidate<T>(
    val item: T,
    val label: String,
    val packageName: String,
)

object NoteAppSuggestions {

    private val exactTokens = setOf(
        "affine",
        "obsidian",
        "notion",
        "keep",
        "onenote",
        "evernote",
        "joplin",
        "logseq",
        "simplenote",
        "anytype",
        "standardnotes",
        "colornote",
        "markor",
        "notebook",
        "notes",
        "note",
        "memo",
        "memos",
        "journal",
        "capacities",
        "craft",
        "bear",
    )

    private val brandSubstrings = listOf(
        "obsidian",
        "notion",
        "onenote",
        "evernote",
        "joplin",
        "logseq",
        "simplenote",
        "anytype",
        "standardnotes",
        "standard notes",
        "colornote",
        "markor",
        "capacities",
    )

    fun isAffine(label: String, packageName: String): Boolean =
        label.contains("affine", ignoreCase = true) ||
            packageName.contains("affine", ignoreCase = true)

    fun <T> partitionNoteCandidates(items: List<NoteCandidate<T>>): Pair<List<T>, List<T>> {
        val suggested = mutableListOf<Pair<Int, NoteCandidate<T>>>()
        val remaining = mutableListOf<NoteCandidate<T>>()

        for (candidate in items) {
            val tier = classifyTier(candidate.label, candidate.packageName)
            if (tier != null) {
                suggested += tier to candidate
            } else {
                remaining += candidate
            }
        }

        val sortedSuggested = suggested
            .sortedWith(
                compareBy<Pair<Int, NoteCandidate<T>>> { it.first }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.second.label }
                    .thenBy { it.second.packageName },
            )
            .map { it.second.item }

        val sortedRemaining = remaining
            .sortedWith(
                compareBy<NoteCandidate<T>, String>(String.CASE_INSENSITIVE_ORDER) { it.label }
                    .thenBy { it.packageName },
            )
            .map { it.item }

        return sortedSuggested to sortedRemaining
    }

    private fun classifyTier(label: String, packageName: String): Int? {
        if (isAffine(label, packageName)) return 0

        val lowerLabel = label.lowercase(Locale.ROOT)
        val lowerPkg = packageName.lowercase(Locale.ROOT)
        if (brandSubstrings.any { it in lowerLabel || it in lowerPkg }) {
            return 1
        }

        val tokens = tokenize(label) + tokenize(packageName)
        if (tokens.any { it in exactTokens }) {
            return 1
        }

        return null
    }

    private fun tokenize(input: String): List<String> {
        val tokens = mutableListOf<String>()
        var start = -1
        for (i in input.indices) {
            val ch = input[i]
            if (!ch.isLetterOrDigit()) {
                if (start >= 0) {
                    tokens += input.substring(start, i).lowercase(Locale.ROOT)
                    start = -1
                }
                continue
            }
            if (start < 0) {
                start = i
                continue
            }
            val prev = input[i - 1]
            if (prev.isLowerCase() && ch.isUpperCase()) {
                tokens += input.substring(start, i).lowercase(Locale.ROOT)
                start = i
            }
        }
        if (start >= 0) {
            tokens += input.substring(start).lowercase(Locale.ROOT)
        }
        return tokens
    }
}
