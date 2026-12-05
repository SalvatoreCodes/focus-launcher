package com.salvatorecodes.focuslauncher.timer

import android.content.Context
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.salvatorecodes.focuslauncher.model.AppEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

class AppTimerManager(context: Context) {

    private val appContext = context.applicationContext
    private val focusInForeground = AtomicBoolean(false)

    private val _activeTimer = MutableStateFlow<ActiveAppTimer?>(null)
    val activeTimer: StateFlow<ActiveAppTimer?> = _activeTimer.asStateFlow()

    private val _isAppGuardRunning = MutableStateFlow(false)
    val isAppGuardRunning: StateFlow<Boolean> = _isAppGuardRunning.asStateFlow()

    private val currentForegroundApp = AtomicReference<String?>(null)
    private val guardBringHome = AtomicReference<((String?) -> Boolean)?>(null)
    private val guardResetDebounce = AtomicReference<(() -> Unit)?>(null)

    fun setFocusInForeground(inForeground: Boolean) {
        focusInForeground.set(inForeground)
        if (inForeground) {
            guardResetDebounce.get()?.invoke()
        }
    }

    fun isFocusInForeground(): Boolean = focusInForeground.get()

    fun setCurrentForegroundApp(packageName: String?) {
        currentForegroundApp.set(packageName)
    }

    fun getCurrentForegroundApp(): String? = currentForegroundApp.get()

    fun registerAppGuard(
        onBringHome: (String?) -> Boolean,
        onResetDebounce: () -> Unit,
    ) {
        guardBringHome.set(onBringHome)
        guardResetDebounce.set(onResetDebounce)
        _isAppGuardRunning.value = true
    }

    fun unregisterAppGuard() {
        _isAppGuardRunning.value = false
        guardBringHome.set(null)
        guardResetDebounce.set(null)
        currentForegroundApp.set(null)
    }

    fun bringFocusHomeFromGuard(expiredAppLabel: String?): Boolean =
        guardBringHome.get()?.invoke(expiredAppLabel) == true

    fun startTimer(entry: AppEntry, durationMinutes: Int) {
        val durationMillis = AppTimerPolicy.durationMinutesToMillis(durationMinutes)
        val endElapsed = SystemClock.elapsedRealtime() + durationMillis
        val timer = ActiveAppTimer(
            appKey = entry.key,
            appLabel = entry.label,
            durationMinutes = durationMinutes,
            endElapsedRealtimeMillis = endElapsed,
        )
        _activeTimer.value = timer
        runCatching {
            ContextCompat.startForegroundService(
                appContext,
                AppTimerService.createStartIntent(appContext, timer),
            )
        }
    }

    fun cancelTimer() {
        _activeTimer.value = null
        AppTimerService.stop(appContext)
    }

    internal fun onServiceActiveTimerChanged(timer: ActiveAppTimer?) {
        _activeTimer.value = timer
    }
}
