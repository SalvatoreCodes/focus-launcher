package com.salvatorecodes.focuslauncher.timer

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.salvatorecodes.focuslauncher.FocusApplication
import com.salvatorecodes.focuslauncher.MainActivity
import com.salvatorecodes.focuslauncher.R
import com.salvatorecodes.focuslauncher.data.SystemActions
import com.salvatorecodes.focuslauncher.model.AppKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AppTimerService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var countdownJob: Job? = null
    private var currentTimer: ActiveAppTimer? = null
    private var notificationManager: NotificationManager? = null

    private val screenWakeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            currentTimer?.let(::startCountdown)
        }
    }

    private val timerManager: AppTimerManager by lazy {
        (application as FocusApplication).container.appTimerManager
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NotificationManager::class.java)
        ensureNotificationChannels()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(
            this,
            screenWakeReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED,
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            cancelAndStop()
            return START_NOT_STICKY
        }

        val parsed = intent?.let(::parseTimerFromIntent)
        val initialLabel = parsed?.appLabel ?: "Focus"
        val initialText = if (parsed != null) {
            AppTimerPolicy.formatRemaining(
                AppTimerPolicy.remainingMillis(parsed.endElapsedRealtimeMillis, SystemClock.elapsedRealtime()),
            )
        } else {
            "Session timer"
        }

        val fgType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(
            this,
            ONGOING_NOTIFICATION_ID,
            buildOngoingNotification(initialLabel, initialText),
            fgType,
        )

        if (parsed == null) {
            cancelAndStop()
            return START_NOT_STICKY
        }

        startCountdown(parsed)
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        countdownJob?.cancel()
        runCatching { unregisterReceiver(screenWakeReceiver) }
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startCountdown(timer: ActiveAppTimer) {
        currentTimer = timer
        timerManager.onServiceActiveTimerChanged(timer)
        countdownJob?.cancel()
        countdownJob = serviceScope.launch {
            var lastShownText: String? = null
            while (true) {
                val remaining = AppTimerPolicy.remainingMillis(
                    endElapsedRealtimeMillis = timer.endElapsedRealtimeMillis,
                    nowElapsedRealtimeMillis = SystemClock.elapsedRealtime(),
                )
                if (remaining <= 0L) {
                    handleExpiration(timer)
                    break
                }
                val text = AppTimerPolicy.formatRemaining(remaining)
                if (text != lastShownText) {
                    lastShownText = text
                    notificationManager?.notify(
                        ONGOING_NOTIFICATION_ID,
                        buildOngoingNotification(timer.appLabel, text),
                    )
                }
                delay(AppTimerPolicy.nextTickDelayMillis(remaining))
            }
        }
    }

    private suspend fun handleExpiration(timer: ActiveAppTimer) {
        currentTimer = null
        timerManager.onServiceActiveTimerChanged(null)

        val audioMode = getSystemService(AudioManager::class.java)?.mode
        val isInCall = audioMode == AudioManager.MODE_IN_CALL ||
            audioMode == AudioManager.MODE_IN_COMMUNICATION ||
            audioMode == AudioManager.MODE_RINGTONE

        val action = AppTimerPolicy.resolveExpirationAction(
            isFocusInForeground = timerManager.isFocusInForeground(),
            isInPhoneCall = isInCall,
            canDrawOverlays = SystemActions.canDrawOverlays(this),
            isAppGuardRunning = timerManager.isAppGuardRunning.value,
            currentForegroundPackage = timerManager.getCurrentForegroundApp(),
            timerPackageName = timer.appKey.packageName,
        )

        when (action) {
            ExpirationAction.SILENT_STOP_ALREADY_HOME,
            ExpirationAction.SILENT_STOP_OTHER_APP,
            -> Unit

            ExpirationAction.SKIP_DURING_CALL -> {
                postExpiredNotification(timer.appLabel)
            }

            ExpirationAction.CLOSE_AND_RETURN_HOME -> {
                val broughtHomeByGuard = if (timerManager.isAppGuardRunning.value) {
                    timerManager.bringFocusHomeFromGuard(timer.appLabel)
                } else {
                    false
                }
                if (!broughtHomeByGuard) {
                    launchFocusHomeWithExpiredNotice(timer.appLabel)
                }
                delay(CLOSE_KILL_DELAY_MS)
                runCatching {
                    getSystemService(ActivityManager::class.java)
                        ?.killBackgroundProcesses(timer.appKey.packageName)
                }
            }

            ExpirationAction.NOTIFY_ONLY_NO_OVERLAY -> {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    launchFocusHomeWithExpiredNotice(timer.appLabel)
                }
                postExpiredNotification(timer.appLabel)
            }
        }

        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun cancelAndStop() {
        countdownJob?.cancel()
        currentTimer = null
        timerManager.onServiceActiveTimerChanged(null)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun launchFocusHomeWithExpiredNotice(appLabel: String) {
        val homeIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT,
            )
            putExtra(EXTRA_EXPIRED_APP_LABEL, appLabel)
        }
        runCatching { startActivity(homeIntent) }
    }

    private fun ensureNotificationChannels() {
        val manager = notificationManager ?: return
        val ongoingChannel = NotificationChannel(
            CHANNEL_ONGOING,
            "Active app timer",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Shows remaining time for an active Focus app session."
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
        }
        val expiredChannel = NotificationChannel(
            CHANNEL_EXPIRED,
            "App timer finished",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Alerts when an app timer finishes if auto-close permission is disabled."
            setShowBadge(false)
        }
        manager.createNotificationChannel(ongoingChannel)
        manager.createNotificationChannel(expiredChannel)
    }

    private fun buildOngoingNotification(appLabel: String, remainingText: String): Notification {
        val openHomeIntent = PendingIntent.getActivity(
            this,
            REQUEST_OPEN_HOME,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val cancelIntent = PendingIntent.getService(
            this,
            REQUEST_CANCEL,
            Intent(this, AppTimerService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ONGOING)
            .setSmallIcon(R.drawable.ic_timer_notification)
            .setColor(Color.BLACK)
            .setContentTitle(appLabel)
            .setContentText(remainingText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setContentIntent(openHomeIntent)
            .addAction(0, "End now", cancelIntent)
            .build()
    }

    private fun postExpiredNotification(appLabel: String) {
        val returnIntent = PendingIntent.getActivity(
            this,
            REQUEST_EXPIRED_HOME,
            Intent(this, MainActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP,
                )
                putExtra(EXTRA_EXPIRED_APP_LABEL, appLabel)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_EXPIRED)
            .setSmallIcon(R.drawable.ic_timer_notification)
            .setColor(Color.BLACK)
            .setContentTitle("Time's up · $appLabel")
            .setContentText("Tap to return to Focus Home")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(returnIntent)
            .addAction(0, "Return to Focus", returnIntent)
            .build()

        runCatching {
            notificationManager?.notify(EXPIRED_NOTIFICATION_ID, notification)
        }
    }

    private fun parseTimerFromIntent(intent: Intent): ActiveAppTimer? {
        val serializedKey = intent.getStringExtra(EXTRA_APP_KEY) ?: return null
        val key = AppKey.parse(serializedKey) ?: return null
        val label = intent.getStringExtra(EXTRA_APP_LABEL)?.takeIf { it.isNotBlank() } ?: return null
        val duration = intent.getIntExtra(EXTRA_DURATION_MINUTES, 0)
        val endElapsed = intent.getLongExtra(EXTRA_END_ELAPSED_MILLIS, 0L)
        if (duration <= 0 || endElapsed <= 0L) return null
        return ActiveAppTimer(
            appKey = key,
            appLabel = label,
            durationMinutes = duration,
            endElapsedRealtimeMillis = endElapsed,
        )
    }

    companion object {
        const val EXTRA_EXPIRED_APP_LABEL = "com.salvatorecodes.focuslauncher.extra.EXPIRED_APP_LABEL"

        private const val ACTION_START = "com.salvatorecodes.focuslauncher.action.START_TIMER"
        private const val ACTION_CANCEL = "com.salvatorecodes.focuslauncher.action.CANCEL_TIMER"
        private const val EXTRA_APP_KEY = "extra_app_key"
        private const val EXTRA_APP_LABEL = "extra_app_label"
        private const val EXTRA_DURATION_MINUTES = "extra_duration_minutes"
        private const val EXTRA_END_ELAPSED_MILLIS = "extra_end_elapsed_millis"

        private const val CHANNEL_ONGOING = "focus_app_timer_ongoing"
        private const val CHANNEL_EXPIRED = "focus_app_timer_expired"
        private const val ONGOING_NOTIFICATION_ID = 2001
        private const val EXPIRED_NOTIFICATION_ID = 2002
        private const val REQUEST_OPEN_HOME = 301
        private const val REQUEST_CANCEL = 302
        private const val REQUEST_EXPIRED_HOME = 303
        private const val CLOSE_KILL_DELAY_MS = 400L

        fun createStartIntent(context: Context, timer: ActiveAppTimer): Intent =
            Intent(context, AppTimerService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_APP_KEY, timer.appKey.serialize())
                putExtra(EXTRA_APP_LABEL, timer.appLabel)
                putExtra(EXTRA_DURATION_MINUTES, timer.durationMinutes)
                putExtra(EXTRA_END_ELAPSED_MILLIS, timer.endElapsedRealtimeMillis)
            }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, AppTimerService::class.java))
            }
        }
    }
}
