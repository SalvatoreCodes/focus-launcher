package com.salvatorecodes.focuslauncher.model

import com.salvatorecodes.focuslauncher.data.PinnedAppsOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppKeyAndPinnedOrderTest {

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
    fun `PinnedAppsOrder enforces order deduplication and max 8 limit`() {
        val keys = (1..10).map { i ->
            AppKey("com.app$i", "com.app$i.MainActivity", 0L)
        }

        var pinned = emptyList<AppKey>()
        for (key in keys) {
            pinned = PinnedAppsOrder.pin(pinned, key)
        }
        assertEquals(MAX_PINNED_APPS, pinned.size)
        assertEquals(keys.take(MAX_PINNED_APPS), pinned)

        // Duplicate pin is ignored
        pinned = PinnedAppsOrder.pin(pinned, keys[0])
        assertEquals(keys.take(MAX_PINNED_APPS), pinned)

        // Move clamping and reordering
        pinned = PinnedAppsOrder.move(pinned, keys[0], -1)
        assertEquals(keys[0], pinned[0])
        pinned = PinnedAppsOrder.move(pinned, keys[0], 1)
        assertEquals(keys[1], pinned[0])
        assertEquals(keys[0], pinned[1])

        // Serialize / parse round-trip preserves exact order
        val roundTripped = PinnedAppsOrder.parse(PinnedAppsOrder.serialize(pinned))
        assertEquals(pinned, roundTripped)

        // Unpin removes item
        val afterUnpin = PinnedAppsOrder.unpin(pinned, keys[0])
        assertEquals(MAX_PINNED_APPS - 1, afterUnpin.size)
    }
}
