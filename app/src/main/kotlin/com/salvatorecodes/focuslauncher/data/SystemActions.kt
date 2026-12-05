package com.salvatorecodes.focuslauncher.data

import android.Manifest
import android.app.SearchManager
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat
import com.salvatorecodes.focuslauncher.guard.FocusAppGuardService

object SystemActions {

    fun isDefaultHomeLauncher(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return runCatching { roleManager.isRoleHeld(RoleManager.ROLE_HOME) }.getOrDefault(false)
            }
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                homeIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolved?.activityInfo?.packageName == context.packageName
    }

    fun createDefaultHomeIntent(context: Context): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun openOverlayPermissionSettings(context: Context) {
        val candidates = listOf(
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}"),
            ),
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION),
        )
        startFirstAvailable(context, candidates)
    }

    fun isAppGuardEnabled(context: Context): Boolean {
        val am = context.getSystemService(AccessibilityManager::class.java)
        if (am != null && !am.isEnabled) {
            return false
        }
        val enabledServices = runCatching {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            )
        }.getOrNull().orEmpty()
        if (enabledServices.isBlank()) return false

        val expectedComponent = ComponentName(context, FocusAppGuardService::class.java)
        val fullName = expectedComponent.flattenToString()
        val shortName = expectedComponent.flattenToShortString()
        return enabledServices
            .split(':')
            .any { token ->
                val trimmed = token.trim()
                trimmed.equals(fullName, ignoreCase = true) ||
                    trimmed.equals(shortName, ignoreCase = true)
            }
    }

    fun openAccessibilitySettings(context: Context) {
        startFirstAvailable(
            context,
            listOf(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
                Intent(Settings.ACTION_SETTINGS),
            ),
        )
    }

    fun openOwnAppInfo(context: Context) {
        startFirstAvailable(
            context,
            listOf(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}"),
                ),
                Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS),
            ),
        )
    }

    fun openHomeSettings(context: Context) {
        startSafely(context, Intent(Settings.ACTION_HOME_SETTINGS))
    }

    fun openClock(context: Context) {
        val pm = context.packageManager
        val candidates = buildList {
            add(Intent(AlarmClock.ACTION_SHOW_ALARMS))
            add(Intent(AlarmClock.ACTION_SHOW_TIMERS))
            pm.getLaunchIntentForPackage("com.google.android.deskclock")?.let(::add)
            pm.getLaunchIntentForPackage("com.android.deskclock")?.let(::add)
        }
        startFirstAvailable(context, candidates)
    }

    fun openCalendar(context: Context) {
        val calendarUri = CalendarContract.CONTENT_URI.buildUpon()
            .appendPath("time")
            .build()
        val candidates = listOf(
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR),
            Intent(Intent.ACTION_VIEW, calendarUri),
        )
        startFirstAvailable(context, candidates)
    }

    fun openCamera(context: Context) {
        val candidates = listOf(
            Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
            Intent(MediaStore.ACTION_IMAGE_CAPTURE),
        )
        startFirstAvailable(context, candidates)
    }

    fun openGoogle(context: Context) {
        val pm = context.packageManager
        val candidates = buildList {
            pm.getLaunchIntentForPackage("com.google.android.googlequicksearchbox")?.let(::add)
            add(Intent(SearchManager.INTENT_ACTION_GLOBAL_SEARCH))
            add(Intent(Intent.ACTION_WEB_SEARCH))
            add(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
        }
        startFirstAvailable(context, candidates)
    }

    fun openDigitalWellbeing(context: Context) {
        val pm = context.packageManager
        val candidates = buildList {
            add(Intent("android.settings.DIGITAL_WELLBEING"))
            pm.getLaunchIntentForPackage("com.google.android.apps.wellbeing")?.let(::add)
            pm.getLaunchIntentForPackage("com.samsung.android.forest")?.let(::add)
            add(Intent(Settings.ACTION_SETTINGS))
        }
        startFirstAvailable(context, candidates)
    }

    fun openDeviceSettings(context: Context) {
        startSafely(context, Intent(Settings.ACTION_SETTINGS))
    }

    private fun startFirstAvailable(context: Context, intents: List<Intent>) {
        for (intent in intents) {
            if (startSafely(context, intent)) return
        }
    }

    private fun startSafely(context: Context, intent: Intent): Boolean {
        val launchIntent = Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }
}
