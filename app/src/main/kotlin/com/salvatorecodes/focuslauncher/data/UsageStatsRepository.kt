package com.salvatorecodes.focuslauncher.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import com.salvatorecodes.focuslauncher.model.DailyUsageSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId

class UsageStatsRepository(private val context: Context) {

    private val appContext = context.applicationContext

    fun hasUsageAccessPermission(): Boolean {
        val appOps = appContext.getSystemService(AppOpsManager::class.java) ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                appContext.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                appContext.packageName,
            )
        }
        return when (mode) {
            AppOpsManager.MODE_ALLOWED -> true
            AppOpsManager.MODE_DEFAULT -> {
                appContext.checkCallingOrSelfPermission(android.Manifest.permission.PACKAGE_USAGE_STATS) ==
                    PackageManager.PERMISSION_GRANTED
            }
            else -> false
        }
    }

    suspend fun loadTodaySummary(): DailyUsageSummary = withContext(Dispatchers.IO) {
        if (!hasUsageAccessPermission()) {
            return@withContext DailyUsageSummary(hasPermission = false)
        }

        val usageStatsManager = appContext.getSystemService(UsageStatsManager::class.java)
            ?: return@withContext DailyUsageSummary(hasPermission = true)

        val now = System.currentTimeMillis()
        val startOfDay = LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val usageEvents = runCatching {
            usageStatsManager.queryEvents(startOfDay, now)
        }.getOrNull() ?: return@withContext DailyUsageSummary(hasPermission = true)

        val records = mutableListOf<UsageEventRecord>()
        val event = UsageEvents.Event()
        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)
            records += UsageEventRecord(
                eventType = event.eventType,
                packageName = event.packageName,
                timestamp = event.timeStamp,
            )
        }

        val (screenTimeMillis, unlockCount) = UsageStatsCalculator.calculate(
            events = records,
            launcherPackageName = appContext.packageName,
            windowStartMillis = startOfDay,
            nowMillis = now,
            useKeyguardHiddenForUnlocks = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P,
        )

        DailyUsageSummary(
            screenTimeMillis = screenTimeMillis,
            unlockCount = unlockCount,
            hasPermission = true,
        )
    }
}
