package com.salvatorecodes.focuslauncher.data

data class UsageEventRecord(
    val eventType: Int,
    val packageName: String?,
    val timestamp: Long,
)

object UsageStatsCalculator {
    const val ACTIVITY_RESUMED = 1
    const val ACTIVITY_PAUSED = 2
    const val SCREEN_INTERACTIVE = 15
    const val SCREEN_NON_INTERACTIVE = 16
    const val KEYGUARD_SHOWN = 17
    const val KEYGUARD_HIDDEN = 18
    const val ACTIVITY_STOPPED = 23
    const val DEVICE_SHUTDOWN = 26

    fun calculate(
        events: List<UsageEventRecord>,
        launcherPackageName: String,
        windowStartMillis: Long,
        nowMillis: Long,
        useKeyguardHiddenForUnlocks: Boolean,
    ): Pair<Long, Int> {
        if (nowMillis <= windowStartMillis || events.isEmpty()) {
            return 0L to 0
        }

        val orderedEvents = events
            .asSequence()
            .filter { it.timestamp in windowStartMillis..nowMillis }
            .sortedBy { it.timestamp }
            .toList()

        var totalMillis = 0L
        var unlockCount = 0
        var activePackage: String? = null
        var activeStartMillis = 0L

        fun closeActiveSession(endMillis: Long) {
            if (activePackage != null) {
                val delta = (endMillis - activeStartMillis).coerceAtLeast(0L)
                totalMillis += delta
                activePackage = null
            }
        }

        for (event in orderedEvents) {
            if (useKeyguardHiddenForUnlocks && event.eventType == KEYGUARD_HIDDEN) {
                unlockCount++
            } else if (!useKeyguardHiddenForUnlocks && event.eventType == SCREEN_INTERACTIVE) {
                unlockCount++
            }

            when (event.eventType) {
                ACTIVITY_RESUMED -> {
                    val pkg = event.packageName
                    if (pkg == launcherPackageName) {
                        closeActiveSession(event.timestamp)
                    } else if (!pkg.isNullOrBlank() && pkg != activePackage) {
                        closeActiveSession(event.timestamp)
                        activePackage = pkg
                        activeStartMillis = event.timestamp
                    }
                }

                ACTIVITY_PAUSED,
                ACTIVITY_STOPPED,
                -> {
                    if (event.packageName != null && event.packageName == activePackage) {
                        closeActiveSession(event.timestamp)
                    }
                }

                SCREEN_NON_INTERACTIVE,
                KEYGUARD_SHOWN,
                DEVICE_SHUTDOWN,
                -> {
                    closeActiveSession(event.timestamp)
                }
            }
        }

        if (activePackage != null) {
            closeActiveSession(nowMillis)
        }

        return totalMillis to unlockCount
    }
}
