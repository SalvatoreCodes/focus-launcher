package com.salvatorecodes.focuslauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSearchFilterTest {

    @Test
    fun `empty query returns case-insensitive alphabetical order`() {
        val items = listOf(
            SearchableItem("3", "youtube"),
            SearchableItem("1", "Calendar"),
            SearchableItem("2", "Notes"),
        )
        val result = AppSearchFilter.filterAndRank(items, "")
        assertEquals(listOf("1", "2", "3"), result)
    }

    @Test
    fun `ranks exact then prefix then word-boundary then acronym then substring`() {
        val items = listOf(
            SearchableItem("sub", "Bitmaps"),
            SearchableItem("acronym", "My Awesome Photo Studio"),
            SearchableItem("word", "Google Maps"),
            SearchableItem("prefix", "Maps Go"),
            SearchableItem("exact", "Maps"),
        )
        val result = AppSearchFilter.filterAndRank(items, "maps")
        assertEquals(listOf("exact", "prefix", "word", "acronym", "sub"), result)
    }

    @Test
    fun `acronym matching resolves multi-word and camelCase labels`() {
        val items = listOf(
            SearchableItem("yt", "YouTube"),
            SearchableItem("gm", "Google Maps"),
            SearchableItem("ytm", "YouTube Music"),
            SearchableItem("other", "Calculator"),
        )
        assertEquals(listOf("gm"), AppSearchFilter.filterAndRank(items, "gm"))
        assertEquals(listOf("yt", "ytm"), AppSearchFilter.filterAndRank(items, "yt"))
    }

    @Test
    fun `normalizes diacritics and ignores query case and surrounding whitespace`() {
        val items = listOf(
            SearchableItem("cafe", "Café Timer"),
            SearchableItem("uber", "Über"),
            SearchableItem("clock", "Clock"),
        )
        assertEquals(listOf("cafe"), AppSearchFilter.filterAndRank(items, "  CAFE "))
        assertEquals(listOf("uber"), AppSearchFilter.filterAndRank(items, "uber"))
    }

    @Test
    fun `indexLetterFor maps A to Z and non-letters to hash`() {
        assertEquals('A', AppSearchFilter.indexLetterFor("alpha"))
        assertEquals('E', AppSearchFilter.indexLetterFor("Éclair"))
        assertEquals('#', AppSearchFilter.indexLetterFor("1Password"))
        assertEquals('#', AppSearchFilter.indexLetterFor("  "))
    }

    @Test
    fun `buildAlphabeticalSections captures first index for each section`() {
        val items = listOf(
            "1Password" to "1",
            "Calendar" to "2",
            "Clock" to "3",
            "Notes" to "4",
        )
        val sections = AppSearchFilter.buildAlphabeticalSections(items)
        assertEquals(
            linkedMapOf(
                '#' to 0,
                'C' to 1,
                'N' to 3,
            ),
            sections,
        )
    }

    @Test
    fun `parsePrivateSpaceQuery only reveals private space when explicitly searched`() {
        val exactPrivate = PrivateSpaceQuery.parsePrivateSpaceQuery("private")
        assertTrue(exactPrivate.showPrivateSpace)
        assertEquals("", exactPrivate.filterQuery)

        val exactSpace = PrivateSpaceQuery.parsePrivateSpaceQuery("  Private   Space  ")
        assertTrue(exactSpace.showPrivateSpace)
        assertEquals("", exactSpace.filterQuery)

        val filteredSpace = PrivateSpaceQuery.parsePrivateSpaceQuery("private space bank")
        assertTrue(filteredSpace.showPrivateSpace)
        assertEquals("bank", filteredSpace.filterQuery)

        for (nonPrivateQuery in listOf("", "p", "pr", "pri", "priv", "bank", "private browser")) {
            val match = PrivateSpaceQuery.parsePrivateSpaceQuery(nonPrivateQuery)
            assertFalse("Expected hidden for '$nonPrivateQuery'", match.showPrivateSpace)
            assertEquals("", match.filterQuery)
        }
    }
}
