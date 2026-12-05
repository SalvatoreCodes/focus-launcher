package com.salvatorecodes.focuslauncher.guard

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.media.AudioManager
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import com.salvatorecodes.focuslauncher.FocusApplication
import com.salvatorecodes.focuslauncher.MainActivity
import com.salvatorecodes.focuslauncher.timer.AppTimerManager
import com.salvatorecodes.focuslauncher.timer.AppTimerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class FocusAppGuardService : AccessibilityService() {

    private var serviceScope: CoroutineScope? = null

    @Volatile
    private var timedPackages: Set<String> = emptySet()

    private var debounceState = GuardDebounceState()

    private val appTimerManager: AppTimerManager by lazy {
        (application as FocusApplication).container.appTimerManager
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceScope?.cancel()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        serviceScope = scope

        val settingsRepository = (application as FocusApplication).container.settingsRepository
        scope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                timedPackages = settings.timedApps.map { it.packageName }.toSet()
            }
        }

        appTimerManager.registerAppGuard(
            onBringHome = ::bringFocusHome,
            onResetDebounce = { debounceState = GuardDebounceState() },
        )
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }

        val audioMode = getSystemService(AudioManager::class.java)?.mode
        val isInCall = audioMode == AudioManager.MODE_IN_CALL ||
            audioMode == AudioManager.MODE_IN_COMMUNICATION ||
            audioMode == AudioManager.MODE_RINGTONE

        val evaluation = AppGuardPolicy.evaluate(
            eventPackage = event.packageName?.toString(),
            launcherPackage = packageName,
            timedPackages = timedPackages,
            activeTimer = appTimerManager.activeTimer.value,
            isInPhoneCall = isInCall,
            nowElapsedMillis = SystemClock.elapsedRealtime(),
            debounceState = debounceState,
            currentForegroundAppPackage = appTimerManager.getCurrentForegroundApp(),
        )

        debounceState = evaluation.nextDebounce
        appTimerManager.setCurrentForegroundApp(evaluation.updatedForegroundAppPackage)

        if (evaluation.decision == GuardDecision.INTERCEPT) {
            val interceptedPkg = evaluation.updatedForegroundAppPackage
            if (!interceptedPkg.isNullOrBlank()) {
                launchInterceptChallenge(interceptedPkg)
            }
        }
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        teardownGuard()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        teardownGuard()
        super.onDestroy()
    }

    private fun teardownGuard() {
        serviceScope?.cancel()
        serviceScope = null
        appTimerManager.unregisterAppGuard()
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
        val launched = runCatching {
            startActivity(intent)
            true
        }.getOrDefault(false)
        if (!launched) {
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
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
        val launched = runCatching {
            startActivity(intent)
            true
        }.getOrDefault(false)
        if (launched) {
            return true
        }
        return performGlobalAction(GLOBAL_ACTION_HOME)
    }

    companion object {
        const val EXTRA_INTERCEPT_PACKAGE = "com.salvatorecodes.focuslauncher.extra.INTERCEPT_PACKAGE"
    }
}
