package com.salvatorecodes.focuslauncher.model

data class DailyUsageSummary(
    val screenTimeMillis: Long = 0L,
    val unlockCount: Int = 0,
    val hasPermission: Boolean = false,
) {
    fun formatSummary(): String {
        val unlockLabel = if (unlockCount == 1) "1 unlock" else "$unlockCount unlocks"
        return "${formatDuration(screenTimeMillis)} · $unlockLabel"
    }

    companion object {
        fun formatDuration(millis: Long): String {
            val totalMinutes = (millis.coerceAtLeast(0L) / 60_000L).toInt()
            val hours = totalMinutes / 60
            val minutes = totalMinutes % 60
            return when {
                hours == 0 -> "${minutes}m"
                minutes == 0 -> "${hours}h"
                else -> "${hours}h ${minutes}m"
            }
        }
    }
}
