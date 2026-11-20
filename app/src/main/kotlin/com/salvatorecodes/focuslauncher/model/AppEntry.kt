package com.salvatorecodes.focuslauncher.model

import android.os.UserHandle

enum class ProfileType {
    PERSONAL,
    WORK,
    CLONE,
    PRIVATE,
}

data class AppKey(
    val packageName: String,
    val activityName: String,
    val userSerialNumber: Long,
) {
    fun serialize(): String = "$userSerialNumber|$packageName|$activityName"

    companion object {
        fun parse(raw: String): AppKey? {
            val parts = raw.trim().split('|', limit = 3)
            if (parts.size != 3) return null
            val serial = parts[0].toLongOrNull() ?: return null
            val pkg = parts[1]
            val activity = parts[2]
            if (pkg.isBlank() || activity.isBlank()) return null
            return AppKey(
                packageName = pkg,
                activityName = activity,
                userSerialNumber = serial,
            )
        }
    }
}

data class AppEntry(
    val key: AppKey,
    val label: String,
    val profileType: ProfileType,
    val userHandle: UserHandle,
    val isSystemApp: Boolean,
    val isSuspended: Boolean,
)

data class AppShortcutEntry(
    val id: String,
    val packageName: String,
    val shortLabel: String,
    val userHandle: UserHandle,
)

data class InstalledAppsState(
    val regularApps: List<AppEntry> = emptyList(),
    val workProfileHandle: UserHandle? = null,
    val isWorkProfilePaused: Boolean = false,
    val privateProfileHandle: UserHandle? = null,
    val isPrivateSpaceLocked: Boolean = true,
    val privateApps: List<AppEntry> = emptyList(),
    val isLoaded: Boolean = false,
)
