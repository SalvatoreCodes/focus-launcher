package com.salvatorecodes.focuslauncher.timer

import android.content.Context
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.salvatorecodes.focuslauncher.model.AppEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

class AppTimerManager(context: Context) {

    private val appContext = context.applicationContext
    private val focusInForeground = AtomicBoolean(false)

    private val _activeTimer = MutableStateFlow<ActiveAppTimer?>(null)
    val activeTimer: StateFlow<ActiveAppTimer?> = _activeTimer.asStateFlow()

    fun setFocusInForeground(inForeground: Boolean) {
        focusInForeground.set(inForeground)
    }

    fun isFocusInForeground(): Boolean = focusInForeground.get()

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
