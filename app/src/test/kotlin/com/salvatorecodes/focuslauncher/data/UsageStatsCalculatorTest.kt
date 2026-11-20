package com.salvatorecodes.focuslauncher.data

import com.salvatorecodes.focuslauncher.model.DailyUsageSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class UsageStatsCalculatorTest {

    private val launcher = "com.salvatorecodes.focuslauncher"
    private val start = 1_000_000L
    private val minute = 60_000L

    @Test
    fun `calculates screen time across app switches and excludes launcher time`() {
        val events = listOf(
            UsageEventRecord(UsageStatsCalculator.KEYGUARD_HIDDEN, "android", start + 1 * minute),
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_RESUMED, launcher, start + 1 * minute),
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_RESUMED, "com.notes", start + 2 * minute),
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_RESUMED, "com.maps", start + 12 * minute),
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_PAUSED, "com.maps", start + 20 * minute),
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_RESUMED, launcher, start + 20 * minute),
            UsageEventRecord(UsageStatsCalculator.SCREEN_NON_INTERACTIVE, "android", start + 25 * minute),
        )

        val (duration, unlocks) = UsageStatsCalculator.calculate(
            events = events,
            launcherPackageName = launcher,
            windowStartMillis = start,
            nowMillis = start + 30 * minute,
            useKeyguardHiddenForUnlocks = true,
        )

        assertEquals(18 * minute, duration)
        assertEquals(1, unlocks)
    }

    @Test
    fun `closes session on keyguard shown or device shutdown and supports pre-P unlock fallback`() {
        val events = listOf(
            UsageEventRecord(UsageStatsCalculator.SCREEN_INTERACTIVE, "android", start + 1 * minute),
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_RESUMED, "com.mail", start + 2 * minute),
            UsageEventRecord(UsageStatsCalculator.KEYGUARD_SHOWN, "android", start + 7 * minute),
            UsageEventRecord(UsageStatsCalculator.SCREEN_INTERACTIVE, "android", start + 15 * minute),
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_RESUMED, "com.music", start + 16 * minute),
            UsageEventRecord(UsageStatsCalculator.DEVICE_SHUTDOWN, "android", start + 20 * minute),
        )

        val (duration, unlocks) = UsageStatsCalculator.calculate(
            events = events,
            launcherPackageName = launcher,
            windowStartMillis = start,
            nowMillis = start + 25 * minute,
            useKeyguardHiddenForUnlocks = false,
        )

        assertEquals(9 * minute, duration)
        assertEquals(2, unlocks)
    }

    @Test
    fun `ignores out-of-window events handles unsorted and duplicate resumes and caps open session`() {
        val events = listOf(
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_RESUMED, "com.old", start - 5 * minute),
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_RESUMED, "com.reader", start + 10 * minute),
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_RESUMED, "com.reader", start + 5 * minute),
            UsageEventRecord(UsageStatsCalculator.ACTIVITY_RESUMED, "com.future", start + 40 * minute),
        )

        val (duration, unlocks) = UsageStatsCalculator.calculate(
            events = events,
            launcherPackageName = launcher,
            windowStartMillis = start,
            nowMillis = start + 25 * minute,
            useKeyguardHiddenForUnlocks = true,
        )

        assertEquals(20 * minute, duration)
        assertEquals(0, unlocks)
    }

    @Test
    fun `formats duration and unlock summary cleanly`() {
        assertEquals("0m", DailyUsageSummary.formatDuration(0L))
        assertEquals("42m", DailyUsageSummary.formatDuration(42 * minute))
        assertEquals("1h", DailyUsageSummary.formatDuration(60 * minute))
        assertEquals("1h 15m", DailyUsageSummary.formatDuration(75 * minute))

        assertEquals("42m · 1 unlock", DailyUsageSummary(42 * minute, 1, true).formatSummary())
        assertEquals("1h 15m · 8 unlocks", DailyUsageSummary(75 * minute, 8, true).formatSummary())
    }
}
