package com.salvatorecodes.focuslauncher.guard

import com.salvatorecodes.focuslauncher.timer.ActiveAppTimer
import com.salvatorecodes.focuslauncher.timer.AppTimerPolicy

enum class GuardDecision {
    IGNORE,
    ALLOW,
    INTERCEPT,
}

data class GuardDebounceState(
    val lastInterceptedPackage: String? = null,
    val lastInterceptElapsedMillis: Long = 0L,
)

data class GuardEvaluation(
    val decision: GuardDecision,
    val nextDebounce: GuardDebounceState,
    val updatedForegroundAppPackage: String?,
)

data class ForegroundPackageEvent(
    val packageName: String,
    val timestampMillis: Long,
)

object AppGuardPolicy {

    const val DEFAULT_DEBOUNCE_MILLIS = 800L

    private val IGNORED_PACKAGES = setOf(
        "com.android.systemui",
        "android",
    )

    fun evaluate(
        eventPackage: String?,
        launcherPackage: String,
        timedPackages: Set<String>,
        activeTimer: ActiveAppTimer?,
        isInPhoneCall: Boolean,
        nowElapsedMillis: Long,
        debounceState: GuardDebounceState,
        currentForegroundAppPackage: String?,
        debounceWindowMillis: Long = DEFAULT_DEBOUNCE_MILLIS,
    ): GuardEvaluation {
        val pkg = eventPackage?.trim().orEmpty()
        if (pkg.isEmpty() || pkg in IGNORED_PACKAGES) {
            return GuardEvaluation(
                decision = GuardDecision.IGNORE,
                nextDebounce = debounceState,
                updatedForegroundAppPackage = currentForegroundAppPackage,
            )
        }

        if (pkg == launcherPackage) {
            return GuardEvaluation(
                decision = GuardDecision.ALLOW,
                nextDebounce = GuardDebounceState(),
                updatedForegroundAppPackage = pkg,
            )
        }

        if (pkg !in timedPackages) {
            return GuardEvaluation(
                decision = GuardDecision.ALLOW,
                nextDebounce = GuardDebounceState(),
                updatedForegroundAppPackage = pkg,
            )
        }

        if (isInPhoneCall) {
            return GuardEvaluation(
                decision = GuardDecision.ALLOW,
                nextDebounce = debounceState,
                updatedForegroundAppPackage = pkg,
            )
        }

        if (activeTimer != null &&
            activeTimer.appKey.packageName == pkg &&
            AppTimerPolicy.remainingMillis(activeTimer.endElapsedRealtimeMillis, nowElapsedMillis) > 0L
        ) {
            return GuardEvaluation(
                decision = GuardDecision.ALLOW,
                nextDebounce = GuardDebounceState(),
                updatedForegroundAppPackage = pkg,
            )
        }

        val elapsedSinceIntercept = nowElapsedMillis - debounceState.lastInterceptElapsedMillis
        if (debounceState.lastInterceptedPackage == pkg &&
            elapsedSinceIntercept in 0L until debounceWindowMillis
        ) {
            return GuardEvaluation(
                decision = GuardDecision.IGNORE,
                nextDebounce = debounceState,
                updatedForegroundAppPackage = pkg,
            )
        }

        return GuardEvaluation(
            decision = GuardDecision.INTERCEPT,
            nextDebounce = GuardDebounceState(
                lastInterceptedPackage = pkg,
                lastInterceptElapsedMillis = nowElapsedMillis,
            ),
            updatedForegroundAppPackage = pkg,
        )
    }

    fun filterNewForegroundEvents(
        events: List<ForegroundPackageEvent>,
        lastProcessedTimestampMillis: Long,
    ): Pair<List<ForegroundPackageEvent>, Long> {
        val fresh = events
            .asSequence()
            .filter { it.packageName.isNotBlank() && it.timestampMillis > lastProcessedTimestampMillis }
            .sortedBy { it.timestampMillis }
            .toList()
        val nextWatermark = fresh.lastOrNull()?.timestampMillis ?: lastProcessedTimestampMillis
        return fresh to nextWatermark
    }

    fun shouldGuardServiceRun(
        timedAppsCount: Int,
        hasUsageAccess: Boolean,
        canDrawOverlays: Boolean,
    ): Boolean = timedAppsCount > 0 && hasUsageAccess && canDrawOverlays
}
