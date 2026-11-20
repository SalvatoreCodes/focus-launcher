package com.salvatorecodes.focuslauncher.data

import java.util.Locale

data class PrivateSpaceMatch(
    val showPrivateSpace: Boolean,
    val filterQuery: String,
)

object PrivateSpaceQuery {

    private val whitespaceRegex = Regex("\\s+")

    fun parsePrivateSpaceQuery(rawQuery: String): PrivateSpaceMatch {
        val normalized = rawQuery.trim()
            .lowercase(Locale.ROOT)
            .replace(whitespaceRegex, " ")
        return when {
            normalized == "private" || normalized == "private space" -> {
                PrivateSpaceMatch(showPrivateSpace = true, filterQuery = "")
            }

            normalized.startsWith("private space ") -> {
                PrivateSpaceMatch(
                    showPrivateSpace = true,
                    filterQuery = normalized.removePrefix("private space ").trim(),
                )
            }

            else -> PrivateSpaceMatch(showPrivateSpace = false, filterQuery = "")
        }
    }
}
