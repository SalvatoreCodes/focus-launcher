package com.salvatorecodes.focuslauncher.guard

import com.salvatorecodes.focuslauncher.model.AppKey
import com.salvatorecodes.focuslauncher.timer.ActiveAppTimer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppGuardPolicyTest {

    private val launcherPkg = "com.salvatorecodes.focuslauncher"
    private val timedPkg = "com.instagram.android"
    private val otherTimedPkg = "com.google.android.youtube"
    private val untimedPkg = "com.android.settings"

    private fun timerFor(pkg: String, endElapsed: Long): ActiveAppTimer =
        ActiveAppTimer(
            appKey = AppKey(pkg, "MainActivity", 0L),
            appLabel = "App",
            durationMinutes = 15,
            endElapsedRealtimeMillis = endElapsed,
        )

    @Test
    fun `allows untimed apps and clears debounce`() {
        val eval = AppGuardPolicy.evaluate(
            eventPackage = untimedPkg,
            launcherPackage = launcherPkg,
            timedPackages = setOf(timedPkg),
            activeTimer = null,
            isInPhoneCall = false,
            nowElapsedMillis = 2_000L,
            debounceState = GuardDebounceState(timedPkg, 1_900L),
            currentForegroundAppPackage = timedPkg,
        )
        assertEquals(GuardDecision.ALLOW, eval.decision)
        assertEquals(untimedPkg, eval.updatedForegroundAppPackage)
        assertNull(eval.nextDebounce.lastInterceptedPackage)
    }

    @Test
    fun `allows launcher package and clears debounce for immediate recents catch`() {
        val eval = AppGuardPolicy.evaluate(
            eventPackage = launcherPkg,
            launcherPackage = launcherPkg,
            timedPackages = setOf(timedPkg),
            activeTimer = null,
            isInPhoneCall = false,
            nowElapsedMillis = 1_100L,
            debounceState = GuardDebounceState(timedPkg, 1_000L),
            currentForegroundAppPackage = timedPkg,
        )
        assertEquals(GuardDecision.ALLOW, eval.decision)
        assertEquals(launcherPkg, eval.updatedForegroundAppPackage)
        assertNull(eval.nextDebounce.lastInterceptedPackage)
    }

    @Test
    fun `ignores system ui and blank packages while preserving current foreground app`() {
        for (ignored in listOf(null, "", "   ", "com.android.systemui", "android")) {
            val eval = AppGuardPolicy.evaluate(
                eventPackage = ignored,
                launcherPackage = launcherPkg,
                timedPackages = setOf(timedPkg),
                activeTimer = null,
                isInPhoneCall = false,
                nowElapsedMillis = 5_000L,
                debounceState = GuardDebounceState(),
                currentForegroundAppPackage = timedPkg,
            )
            assertEquals(GuardDecision.IGNORE, eval.decision)
            assertEquals(timedPkg, eval.updatedForegroundAppPackage)
        }
    }

    @Test
    fun `intercepts timed app when no timer or timer expired`() {
        val noTimer = AppGuardPolicy.evaluate(
            eventPackage = timedPkg,
            launcherPackage = launcherPkg,
            timedPackages = setOf(timedPkg),
            activeTimer = null,
            isInPhoneCall = false,
            nowElapsedMillis = 5_000L,
            debounceState = GuardDebounceState(),
            currentForegroundAppPackage = launcherPkg,
        )
        assertEquals(GuardDecision.INTERCEPT, noTimer.decision)
        assertEquals(timedPkg, noTimer.updatedForegroundAppPackage)
        assertEquals(timedPkg, noTimer.nextDebounce.lastInterceptedPackage)

        val expiredTimer = AppGuardPolicy.evaluate(
            eventPackage = timedPkg,
            launcherPackage = launcherPkg,
            timedPackages = setOf(timedPkg),
            activeTimer = timerFor(timedPkg, endElapsed = 4_999L),
            isInPhoneCall = false,
            nowElapsedMillis = 5_000L,
            debounceState = GuardDebounceState(),
            currentForegroundAppPackage = launcherPkg,
        )
        assertEquals(GuardDecision.INTERCEPT, expiredTimer.decision)
    }

    @Test
    fun `allows timed app with active unexpired timer for same package`() {
        val eval = AppGuardPolicy.evaluate(
            eventPackage = timedPkg,
            launcherPackage = launcherPkg,
            timedPackages = setOf(timedPkg, otherTimedPkg),
            activeTimer = timerFor(timedPkg, endElapsed = 10_000L),
            isInPhoneCall = false,
            nowElapsedMillis = 5_000L,
            debounceState = GuardDebounceState(),
            currentForegroundAppPackage = launcherPkg,
        )
        assertEquals(GuardDecision.ALLOW, eval.decision)
        assertEquals(timedPkg, eval.updatedForegroundAppPackage)
    }

    @Test
    fun `intercepts different timed app even when another timed app has active timer`() {
        val eval = AppGuardPolicy.evaluate(
            eventPackage = otherTimedPkg,
            launcherPackage = launcherPkg,
            timedPackages = setOf(timedPkg, otherTimedPkg),
            activeTimer = timerFor(timedPkg, endElapsed = 10_000L),
            isInPhoneCall = false,
            nowElapsedMillis = 5_000L,
            debounceState = GuardDebounceState(),
            currentForegroundAppPackage = timedPkg,
        )
        assertEquals(GuardDecision.INTERCEPT, eval.decision)
        assertEquals(otherTimedPkg, eval.updatedForegroundAppPackage)
    }

    @Test
    fun `allows timed app during active phone call`() {
        val eval = AppGuardPolicy.evaluate(
            eventPackage = timedPkg,
            launcherPackage = launcherPkg,
            timedPackages = setOf(timedPkg),
            activeTimer = null,
            isInPhoneCall = true,
            nowElapsedMillis = 5_000L,
            debounceState = GuardDebounceState(),
            currentForegroundAppPackage = launcherPkg,
        )
        assertEquals(GuardDecision.ALLOW, eval.decision)
    }

    @Test
    fun `debounces rapid duplicate window events then intercepts again once window passes`() {
        val first = AppGuardPolicy.evaluate(
            eventPackage = timedPkg,
            launcherPackage = launcherPkg,
            timedPackages = setOf(timedPkg),
            activeTimer = null,
            isInPhoneCall = false,
            nowElapsedMillis = 1_000L,
            debounceState = GuardDebounceState(),
            currentForegroundAppPackage = launcherPkg,
        )
        assertEquals(GuardDecision.INTERCEPT, first.decision)

        val rapidRepeat = AppGuardPolicy.evaluate(
            eventPackage = timedPkg,
            launcherPackage = launcherPkg,
            timedPackages = setOf(timedPkg),
            activeTimer = null,
            isInPhoneCall = false,
            nowElapsedMillis = 1_300L,
            debounceState = first.nextDebounce,
            currentForegroundAppPackage = timedPkg,
        )
        assertEquals(GuardDecision.IGNORE, rapidRepeat.decision)

        val afterWindow = AppGuardPolicy.evaluate(
            eventPackage = timedPkg,
            launcherPackage = launcherPkg,
            timedPackages = setOf(timedPkg),
            activeTimer = null,
            isInPhoneCall = false,
            nowElapsedMillis = 2_000L,
            debounceState = rapidRepeat.nextDebounce,
            currentForegroundAppPackage = timedPkg,
        )
        assertEquals(GuardDecision.INTERCEPT, afterWindow.decision)
    }

    @Test
    fun `filterNewForegroundEvents filters watermark, blanks, and sorts ascending`() {
        val events = listOf(
            ForegroundPackageEvent(timedPkg, 1_500L),
            ForegroundPackageEvent("   ", 1_600L),
            ForegroundPackageEvent(launcherPkg, 1_000L),
            ForegroundPackageEvent(untimedPkg, 1_200L),
            ForegroundPackageEvent(otherTimedPkg, 1_900L),
        )
        val (fresh, nextWatermark) = AppGuardPolicy.filterNewForegroundEvents(
            events = events,
            lastProcessedTimestampMillis = 1_000L,
        )
        assertEquals(
            listOf(
                ForegroundPackageEvent(untimedPkg, 1_200L),
                ForegroundPackageEvent(timedPkg, 1_500L),
                ForegroundPackageEvent(otherTimedPkg, 1_900L),
            ),
            fresh,
        )
        assertEquals(1_900L, nextWatermark)

        val (emptyFresh, unchangedWatermark) = AppGuardPolicy.filterNewForegroundEvents(
            events = listOf(ForegroundPackageEvent(timedPkg, 1_900L)),
            lastProcessedTimestampMillis = nextWatermark,
        )
        assertTrue(emptyFresh.isEmpty())
        assertEquals(1_900L, unchangedWatermark)
    }

    @Test
    fun `shouldGuardServiceRun requires timed apps, usage access, and overlay permission`() {
        assertTrue(AppGuardPolicy.shouldGuardServiceRun(timedAppsCount = 1, hasUsageAccess = true, canDrawOverlays = true))
        assertFalse(AppGuardPolicy.shouldGuardServiceRun(timedAppsCount = 0, hasUsageAccess = true, canDrawOverlays = true))
        assertFalse(AppGuardPolicy.shouldGuardServiceRun(timedAppsCount = 2, hasUsageAccess = false, canDrawOverlays = true))
        assertFalse(AppGuardPolicy.shouldGuardServiceRun(timedAppsCount = 2, hasUsageAccess = true, canDrawOverlays = false))
    }
}
