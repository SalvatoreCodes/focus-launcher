package com.salvatorecodes.focuslauncher.timer

import com.salvatorecodes.focuslauncher.model.AppKey
import kotlin.math.ceil

val APP_TIMER_PRESET_MINUTES: List<Int> = listOf(15, 30, 60)

data class ActiveAppTimer(
    val appKey: AppKey,
    val appLabel: String,
    val durationMinutes: Int,
    val endElapsedRealtimeMillis: Long,
)

enum class ExpirationAction {
    SILENT_STOP_ALREADY_HOME,
    SILENT_STOP_OTHER_APP,
    SKIP_DURING_CALL,
    CLOSE_AND_RETURN_HOME,
    NOTIFY_ONLY_NO_OVERLAY,
}

object AppTimerPolicy {

    fun durationMinutesToMillis(minutes: Int): Long =
        minutes.coerceAtLeast(1) * 60_000L

    fun remainingMillis(
        endElapsedRealtimeMillis: Long,
        nowElapsedRealtimeMillis: Long,
    ): Long = (endElapsedRealtimeMillis - nowElapsedRealtimeMillis).coerceAtLeast(0L)

    fun formatRemaining(remainingMillis: Long): String {
        if (remainingMillis <= 0L) return "Time's up"
        if (remainingMillis < 60_000L) return "< 1 min left"
        val minutes = ceil(remainingMillis / 60_000.0).toInt()
        return "$minutes min left"
    }

    fun nextTickDelayMillis(remainingMillis: Long): Long {
        if (remainingMillis <= 0L) return 0L
        return if (remainingMillis <= 60_000L) {
            minOf(remainingMillis, 1_000L)
        } else {
            minOf(remainingMillis, 30_000L)
        }
    }

    fun resolveExpirationAction(
        isFocusInForeground: Boolean,
        isInPhoneCall: Boolean,
        canDrawOverlays: Boolean,
        isAppGuardRunning: Boolean = false,
        currentForegroundPackage: String? = null,
        timerPackageName: String? = null,
    ): ExpirationAction = when {
        isFocusInForeground -> ExpirationAction.SILENT_STOP_ALREADY_HOME
        isAppGuardRunning &&
            currentForegroundPackage != null &&
            timerPackageName != null &&
            currentForegroundPackage != timerPackageName -> ExpirationAction.SILENT_STOP_OTHER_APP

        isInPhoneCall -> ExpirationAction.SKIP_DURING_CALL
        canDrawOverlays || isAppGuardRunning -> ExpirationAction.CLOSE_AND_RETURN_HOME
        else -> ExpirationAction.NOTIFY_ONLY_NO_OVERLAY
    }
}
