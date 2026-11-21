package com.salvatorecodes.focuslauncher.model

import com.salvatorecodes.focuslauncher.data.TimedAppsCodec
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

    @Test
    fun `TimedAppsCodec round-trips multi-profile keys deduplicates and ignores malformed lines`() {
        val personal = AppKey("com.instagram.android", "com.instagram.mainactivity.LauncherActivity", 0L)
        val work = AppKey("com.Slack", "com.Slack.HomeActivity", 10L)

        val parsed = TimedAppsCodec.parse(
            listOf(
                personal.serialize(),
                "bad_line",
                work.serialize(),
                "",
                personal.serialize(),
            ).joinToString("\n"),
        )
        assertEquals(setOf(personal, work), parsed)

        val roundTripped = TimedAppsCodec.parse(TimedAppsCodec.serialize(parsed))
        assertEquals(parsed, roundTripped)

        val toggledOff = TimedAppsCodec.toggle(parsed, personal)
        assertEquals(setOf(work), toggledOff)

        val toggledOn = TimedAppsCodec.toggle(toggledOff, personal)
        assertEquals(setOf(personal, work), toggledOn)
    }
}
