package com.salvatorecodes.focuslauncher.timer

import org.junit.Assert.assertEquals
import org.junit.Test

class AppTimerPolicyTest {

    @Test
    fun `presets match 15 30 and 60 minutes and convert to millis`() {
        assertEquals(listOf(15, 30, 60), APP_TIMER_PRESET_MINUTES)
        assertEquals(900_000L, AppTimerPolicy.durationMinutesToMillis(15))
        assertEquals(1_800_000L, AppTimerPolicy.durationMinutesToMillis(30))
        assertEquals(3_600_000L, AppTimerPolicy.durationMinutesToMillis(60))
        assertEquals(60_000L, AppTimerPolicy.durationMinutesToMillis(0))
    }

    @Test
    fun `remainingMillis clamps negative delta and formatRemaining rounds up cleanly`() {
        assertEquals(0L, AppTimerPolicy.remainingMillis(1000L, 1500L))
        assertEquals("Time's up", AppTimerPolicy.formatRemaining(0L))
        assertEquals("< 1 min left", AppTimerPolicy.formatRemaining(59_999L))
        assertEquals("1 min left", AppTimerPolicy.formatRemaining(60_000L))
        assertEquals("2 min left", AppTimerPolicy.formatRemaining(60_001L))
        assertEquals("15 min left", AppTimerPolicy.formatRemaining(15 * 60_000L))
    }

    @Test
    fun `nextTickDelayMillis uses 30s cadence above 1 minute and 1s inside final minute`() {
        assertEquals(0L, AppTimerPolicy.nextTickDelayMillis(0L))
        assertEquals(1_000L, AppTimerPolicy.nextTickDelayMillis(60_000L))
        assertEquals(750L, AppTimerPolicy.nextTickDelayMillis(750L))
        assertEquals(30_000L, AppTimerPolicy.nextTickDelayMillis(60_001L))
        assertEquals(30_000L, AppTimerPolicy.nextTickDelayMillis(15 * 60_000L))
    }

    @Test
    fun `resolveExpirationAction prioritizes home then phone call then overlay permission`() {
        assertEquals(
            ExpirationAction.SILENT_STOP_ALREADY_HOME,
            AppTimerPolicy.resolveExpirationAction(
                isFocusInForeground = true,
                isInPhoneCall = false,
                canDrawOverlays = true,
            ),
        )
        assertEquals(
            ExpirationAction.SKIP_DURING_CALL,
            AppTimerPolicy.resolveExpirationAction(
                isFocusInForeground = false,
                isInPhoneCall = true,
                canDrawOverlays = true,
            ),
        )
        assertEquals(
            ExpirationAction.CLOSE_AND_RETURN_HOME,
            AppTimerPolicy.resolveExpirationAction(
                isFocusInForeground = false,
                isInPhoneCall = false,
                canDrawOverlays = true,
            ),
        )
        assertEquals(
            ExpirationAction.NOTIFY_ONLY_NO_OVERLAY,
            AppTimerPolicy.resolveExpirationAction(
                isFocusInForeground = false,
                isInPhoneCall = false,
                canDrawOverlays = false,
            ),
        )
        assertEquals(
            ExpirationAction.SILENT_STOP_OTHER_APP,
            AppTimerPolicy.resolveExpirationAction(
                isFocusInForeground = false,
                isInPhoneCall = false,
                canDrawOverlays = true,
                isAppGuardRunning = true,
                currentForegroundPackage = "com.google.android.apps.maps",
                timerPackageName = "com.instagram.android",
            ),
        )
        assertEquals(
            ExpirationAction.CLOSE_AND_RETURN_HOME,
            AppTimerPolicy.resolveExpirationAction(
                isFocusInForeground = false,
                isInPhoneCall = false,
                canDrawOverlays = false,
                isAppGuardRunning = true,
                currentForegroundPackage = "com.instagram.android",
                timerPackageName = "com.instagram.android",
            ),
        )
    }
}
