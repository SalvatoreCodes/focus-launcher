package com.salvatorecodes.focuslauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteAppSuggestionsTest {

    @Test
    fun `places AFFiNE first ahead of other note apps and separates non-note apps`() {
        val candidates = listOf(
            NoteCandidate("settings", "Settings", "com.android.settings"),
            NoteCandidate("obsidian", "Obsidian", "md.obsidian"),
            NoteCandidate("keep", "Keep Notes", "com.google.android.keep"),
            NoteCandidate("minecraft", "Minecraft", "com.mojang.minecraftpe"),
            NoteCandidate("affine", "AFFiNE", "app.affine.pro"),
            NoteCandidate("notion", "Notion", "notion.id"),
            NoteCandidate("samsung_notes", "Samsung Notes", "com.samsung.android.app.notes"),
        )

        val (suggested, remaining) = NoteAppSuggestions.partitionNoteCandidates(candidates)

        assertEquals(listOf("affine", "keep", "notion", "obsidian", "samsung_notes"), suggested)
        assertEquals(listOf("minecraft", "settings"), remaining)
        assertTrue(NoteAppSuggestions.isAffine("AFFiNE", "app.affine.pro"))
        assertFalse(NoteAppSuggestions.isAffine("Obsidian", "md.obsidian"))
    }

    @Test
    fun `handles missing AFFiNE cleanly while keeping note apps suggested`() {
        val candidates = listOf(
            NoteCandidate("camera", "Camera", "com.android.camera"),
            NoteCandidate("notes", "Notes", "org.fossify.notes"),
            NoteCandidate("browser", "Browser", "org.mozilla.firefox"),
            NoteCandidate("joplin", "Joplin", "net.cozic.joplin"),
        )

        val (suggested, remaining) = NoteAppSuggestions.partitionNoteCandidates(candidates)

        assertEquals(listOf("joplin", "notes"), suggested)
        assertEquals(listOf("browser", "camera"), remaining)
    }
}
