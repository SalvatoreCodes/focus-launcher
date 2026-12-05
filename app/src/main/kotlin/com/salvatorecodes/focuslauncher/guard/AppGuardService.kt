package com.salvatorecodes.focuslauncher.guard

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.salvatorecodes.focuslauncher.FocusApplication
import com.salvatorecodes.focuslauncher.MainActivity
import com.salvatorecodes.focuslauncher.R
import com.salvatorecodes.focuslauncher.data.SystemActions
import com.salvatorecodes.focuslauncher.timer.AppTimerManager
import com.salvatorecodes.focuslauncher.timer.AppTimerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AppGuardService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var pollingJob: Job? = null
    private var settingsJob: Job? = null
    private var notificationManager: NotificationManager? = null

    @Volatile
    private var timedPackages: Set<String> = emptySet()

    private var debounceState = GuardDebounceState()
    private var lastProcessedTimestampMillis = 0L

    private val appTimerManager: AppTimerManager by lazy {
        (application as FocusApplication).container.appTimerManager
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> stopPolling()
                Intent.ACTION_SCREEN_ON,
                Intent.ACTION_USER_PRESENT,
                -> startPollingIfInteractive()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NotificationManager::class.java)
        ensureNotificationChannel()
        lastProcessedTimestampMillis = System.currentTimeMillis()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(
            this,
            screenReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED,
        )

        appTimerManager.registerAppGuard(
            onBringHome = ::bringFocusHome,
            onResetDebounce = { debounceState = GuardDebounceState() },
        )

        val settingsRepository = (application as FocusApplication).container.settingsRepository
        settingsJob = serviceScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                timedPackages = settings.timedApps.map { it.packageName }.toSet()
                if (!AppGuardPolicy.shouldGuardServiceRun(
                        timedAppsCount = settings.timedApps.size,
                        hasUsageAccess = SystemActions.hasUsageStatsPermission(this@AppGuardService),
                        canDrawOverlays = SystemActions.canDrawOverlays(this@AppGuardService),
                    )
                ) {
                    stopGuardAndSelf()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val fgType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(
            this,
            GUARD_NOTIFICATION_ID,
            buildNotification(),
            fgType,
        )

        if (!SystemActions.hasUsageStatsPermission(this) ||
            !SystemActions.canDrawOverlays(this)
        ) {
            stopGuardAndSelf()
            return START_NOT_STICKY
        }

        startPollingIfInteractive()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopPolling()
        settingsJob?.cancel()
        runCatching { unregisterReceiver(screenReceiver) }
        appTimerManager.unregisterAppGuard()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startPollingIfInteractive() {
        val powerManager = getSystemService(PowerManager::class.java)
        if (powerManager != null && !powerManager.isInteractive) {
            stopPolling()
            return
        }
        if (pollingJob?.isActive == true) return
        pollingJob = serviceScope.launch {
            while (isActive) {
                pollUsageEvents()
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    private fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    private fun stopGuardAndSelf() {
        stopPolling()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun pollUsageEvents() {
        val usageStatsManager = getSystemService(UsageStatsManager::class.java) ?: return
        if (!SystemActions.hasUsageStatsPermission(this) || !SystemActions.canDrawOverlays(this)) {
            stopGuardAndSelf()
            return
        }

        val nowWall = System.currentTimeMillis()
        val windowStart = (lastProcessedTimestampMillis - EVENT_OVERLAP_MS)
            .coerceAtLeast(nowWall - MAX_LOOKBACK_MS)
        if (nowWall <= windowStart) return

        val usageEvents = runCatching {
            usageStatsManager.queryEvents(windowStart, nowWall)
        }.getOrNull() ?: return

        val collected = mutableListOf<ForegroundPackageEvent>()
        val event = UsageEvents.Event()
        val resumedType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            UsageEvents.Event.ACTIVITY_RESUMED
        } else {
            @Suppress("DEPRECATION")
            UsageEvents.Event.MOVE_TO_FOREGROUND
        }

        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)
            if (event.eventType == resumedType) {
                val pkg = event.packageName
                if (!pkg.isNullOrBlank()) {
                    collected += ForegroundPackageEvent(
                        packageName = pkg,
                        timestampMillis = event.timeStamp,
                    )
                }
            }
        }

        val (freshEvents, nextWatermark) = AppGuardPolicy.filterNewForegroundEvents(
            events = collected,
            lastProcessedTimestampMillis = lastProcessedTimestampMillis,
        )
        lastProcessedTimestampMillis = nextWatermark
        if (freshEvents.isEmpty()) return

        val audioMode = getSystemService(AudioManager::class.java)?.mode
        val isInCall = audioMode == AudioManager.MODE_IN_CALL ||
            audioMode == AudioManager.MODE_IN_COMMUNICATION ||
            audioMode == AudioManager.MODE_RINGTONE

        val timedSnapshot = timedPackages
        val nowElapsed = SystemClock.elapsedRealtime()
        for (fgEvent in freshEvents) {
            val evaluation = AppGuardPolicy.evaluate(
                eventPackage = fgEvent.packageName,
                launcherPackage = packageName,
                timedPackages = timedSnapshot,
                activeTimer = appTimerManager.activeTimer.value,
                isInPhoneCall = isInCall,
                nowElapsedMillis = nowElapsed,
                debounceState = debounceState,
                currentForegroundAppPackage = appTimerManager.getCurrentForegroundApp(),
            )
            debounceState = evaluation.nextDebounce
            appTimerManager.setCurrentForegroundApp(evaluation.updatedForegroundAppPackage)

            if (evaluation.decision == GuardDecision.INTERCEPT) {
                val pkg = evaluation.updatedForegroundAppPackage
                if (!pkg.isNullOrBlank()) {
                    launchInterceptChallenge(pkg)
                    break
                }
            }
        }
    }

    private fun launchInterceptChallenge(targetPackage: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT,
            )
            putExtra(EXTRA_INTERCEPT_PACKAGE, targetPackage)
        }
        runCatching { startActivity(intent) }
    }

    private fun bringFocusHome(expiredAppLabel: String?): Boolean {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT,
            )
            if (!expiredAppLabel.isNullOrBlank()) {
                putExtra(AppTimerService.EXTRA_EXPIRED_APP_LABEL, expiredAppLabel)
            }
        }
        return runCatching {
            startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun ensureNotificationChannel() {
        val manager = notificationManager ?: return
        val channel = NotificationChannel(
            CHANNEL_GUARD,
            "App guard",
            NotificationManager.IMPORTANCE_MIN,
        ).apply {
            description = "Keeps timed app protection active when apps are opened from Recents."
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openHomeIntent = PendingIntent.getActivity(
            this,
            REQUEST_OPEN_HOME,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_GUARD)
            .setSmallIcon(R.drawable.ic_timer_notification)
            .setColor(Color.BLACK)
            .setContentTitle("Focus guard active")
            .setContentText("Monitoring timed apps")
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(openHomeIntent)
            .build()
    }

    companion object {
        const val EXTRA_INTERCEPT_PACKAGE = "com.salvatorecodes.focuslauncher.extra.INTERCEPT_PACKAGE"

        private const val CHANNEL_GUARD = "focus_app_guard"
        private const val GUARD_NOTIFICATION_ID = 2003
        private const val REQUEST_OPEN_HOME = 304
        private const val POLL_INTERVAL_MS = 750L
        private const val EVENT_OVERLAP_MS = 500L
        private const val MAX_LOOKBACK_MS = 5_000L

        fun sync(context: Context, timedAppsCount: Int) {
            val shouldRun = AppGuardPolicy.shouldGuardServiceRun(
                timedAppsCount = timedAppsCount,
                hasUsageAccess = SystemActions.hasUsageStatsPermission(context),
                canDrawOverlays = SystemActions.canDrawOverlays(context),
            )
            val serviceIntent = Intent(context, AppGuardService::class.java)
            if (shouldRun) {
                runCatching {
                    ContextCompat.startForegroundService(context, serviceIntent)
                }
            } else {
                runCatching {
                    context.stopService(serviceIntent)
                }
            }
        }
    }
}
