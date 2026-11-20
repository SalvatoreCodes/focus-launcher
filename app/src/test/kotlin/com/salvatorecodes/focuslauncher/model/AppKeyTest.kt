package com.salvatorecodes.focuslauncher.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppKeyTest {

    @Test
    fun `AppKey round-trip preserves package activity and user serial`() {
        val personal = AppKey("com.example.notes", "com.example.notes.MainActivity", 0L)
        val work = AppKey("com.example.notes", "com.example.notes.MainActivity", 10L)

        assertEquals(personal, AppKey.parse(personal.serialize()))
        assertEquals(work, AppKey.parse(work.serialize()))
    }

    @Test
    fun `AppKey parse rejects malformed inputs`() {
        assertNull(AppKey.parse(""))
        assertNull(AppKey.parse("only_one_part"))
        assertNull(AppKey.parse("abc|com.pkg|Main"))
        assertNull(AppKey.parse("0||Main"))
        assertNull(AppKey.parse("0|com.pkg|"))
    }
}
