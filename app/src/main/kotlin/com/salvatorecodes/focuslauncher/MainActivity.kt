package com.salvatorecodes.focuslauncher

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salvatorecodes.focuslauncher.data.SystemActions
import com.salvatorecodes.focuslauncher.guard.FocusAppGuardService
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.timer.AppTimerPolicy
import com.salvatorecodes.focuslauncher.timer.AppTimerService
import com.salvatorecodes.focuslauncher.ui.LauncherDestination
import com.salvatorecodes.focuslauncher.ui.LauncherViewModel
import com.salvatorecodes.focuslauncher.ui.components.AppActionSheet
import com.salvatorecodes.focuslauncher.ui.components.AppTimerPromptSheet
import com.salvatorecodes.focuslauncher.ui.components.NoteAppPickerSheet
import com.salvatorecodes.focuslauncher.ui.components.TimerExpiredSheet
import com.salvatorecodes.focuslauncher.ui.screens.AppDrawerScreen
import com.salvatorecodes.focuslauncher.ui.screens.HomeScreen
import com.salvatorecodes.focuslauncher.ui.screens.MindChallengeScreen
import com.salvatorecodes.focuslauncher.ui.screens.SettingsScreen
import com.salvatorecodes.focuslauncher.ui.screens.TimedAppsScreen
import com.salvatorecodes.focuslauncher.ui.theme.FocusTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels {
        val container = (application as FocusApplication).container
        LauncherViewModel.Factory(
            appContext = applicationContext,
            appRepository = container.appRepository,
            settingsRepository = container.settingsRepository,
            flashlightController = container.flashlightController,
            appTimerManager = container.appTimerManager,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        handleIncomingIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            val container = (application as FocusApplication).container
            val flashlightController = container.flashlightController
            val appTimerManager = container.appTimerManager

            val roleRequestLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult(),
            ) {
                viewModel.refreshSystemState()
            }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) {
                viewModel.refreshSystemState()
            }

            LaunchedEffect(uiState.settings.theme) {
                val isLight = uiState.settings.theme == MonochromeTheme.PAPER_WHITE
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = isLight
                controller.isAppearanceLightNavigationBars = isLight
                window.decorView.setBackgroundColor(if (isLight) Color.WHITE else Color.BLACK)
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> flashlightController.start()
                        Lifecycle.Event.ON_RESUME -> {
                            appTimerManager.setFocusInForeground(true)
                            viewModel.refreshSystemState()
                        }

                        Lifecycle.Event.ON_PAUSE -> appTimerManager.setFocusInForeground(false)
                        Lifecycle.Event.ON_STOP -> flashlightController.stop()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)

                val timeReceiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        viewModel.updateTime(System.currentTimeMillis())
                    }
                }
                val filter = IntentFilter().apply {
                    addAction(Intent.ACTION_TIME_TICK)
                    addAction(Intent.ACTION_TIME_CHANGED)
                    addAction(Intent.ACTION_TIMEZONE_CHANGED)
                }
                ContextCompat.registerReceiver(
                    this@MainActivity,
                    timeReceiver,
                    filter,
                    ContextCompat.RECEIVER_EXPORTED,
                )

                onDispose {
                    appTimerManager.setFocusInForeground(false)
                    flashlightController.stop()
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    runCatching { unregisterReceiver(timeReceiver) }
                }
            }

            BackHandler(enabled = true) {
                when {
                    uiState.expiredTimerAppLabel != null -> viewModel.dismissExpiredTimerBanner()
                    uiState.challengeSession != null -> viewModel.dismissChallenge()
                    uiState.pendingTimerLaunch != null -> viewModel.dismissTimerPrompt()
                    uiState.showNoteAppPicker -> viewModel.dismissNoteAppPicker()
                    uiState.selectedAppForSheet != null -> viewModel.dismissAppMenu()
                    uiState.destination == LauncherDestination.TIMED_APPS -> viewModel.closeTimedAppsSettings()
                    uiState.destination == LauncherDestination.SETTINGS -> viewModel.closeSettings()
                    uiState.destination == LauncherDestination.DRAWER -> {
                        if (uiState.searchQuery.isNotEmpty()) {
                            viewModel.onSearchQueryChange("")
                        } else {
                            viewModel.returnHome()
                        }
                    }

                    else -> Unit
                }
            }

            FocusTheme(
                theme = uiState.settings.theme,
                textScale = uiState.settings.textScale,
            ) {
                val activeChallenge = uiState.challengeSession
                if (activeChallenge != null) {
                    MindChallengeScreen(
                        session = activeChallenge,
                        onSubmitNumeric = viewModel::submitNumericChallengeAnswer,
                        onSubmitText = viewModel::submitTextChallengeAnswer,
                        onSubmitChoice = viewModel::submitMultipleChoiceAnswer,
                        onSubmitSudoku = viewModel::submitSudokuAnswer,
                        onSubmitVisualMatrix = viewModel::submitVisualMatrixAnswer,
                        onSubmitGridMemory = viewModel::submitGridMemoryAnswer,
                        onSubmitDigitMemory = viewModel::submitDigitMemoryAnswer,
                        onNextPractice = viewModel::nextPracticeChallenge,
                        onDismiss = viewModel::dismissChallenge,
                    )
                } else {
                    when (uiState.destination) {
                        LauncherDestination.HOME -> {
                            HomeScreen(
                                state = uiState,
                                onOpenDrawer = viewModel::openDrawer,
                                onOpenGoogle = {
                                    viewModel.cancelActiveTimer()
                                    SystemActions.openGoogle(this@MainActivity)
                                },
                                onOpenNoteApp = viewModel::onSwipeLeftToRight,
                                onOpenSettings = viewModel::openSettings,
                                onOpenClock = { SystemActions.openClock(this@MainActivity) },
                                onOpenCalendar = { SystemActions.openCalendar(this@MainActivity) },
                                onToggleFlashlight = viewModel::toggleFlashlight,
                                onOpenCamera = {
                                    viewModel.cancelActiveTimer()
                                    SystemActions.openCamera(this@MainActivity)
                                },
                            )
                        }

                        LauncherDestination.DRAWER -> {
                            AppDrawerScreen(
                                state = uiState,
                                onQueryChange = viewModel::onSearchQueryChange,
                                onLaunchTopMatch = viewModel::launchTopSearchMatch,
                                onLaunchApp = viewModel::launchApp,
                                onOpenAppMenu = viewModel::openAppMenu,
                                onToggleWorkProfile = viewModel::toggleWorkProfilePause,
                                onTogglePrivateSpace = viewModel::togglePrivateSpaceLock,
                                onBackHome = viewModel::returnHome,
                                onOpenSettings = viewModel::openSettings,
                            )
                        }

                        LauncherDestination.SETTINGS -> {
                            SettingsScreen(
                                state = uiState,
                                onBack = viewModel::closeSettings,
                                onSelectTheme = viewModel::setTheme,
                                onSelectTextScale = viewModel::setTextScale,
                                onOpenNoteAppPicker = viewModel::openNoteAppPickerFromSettings,
                                onOpenTimedApps = viewModel::openTimedAppsSettings,
                                onOpenAppGuardSettings = {
                                    SystemActions.openAccessibilitySettings(this@MainActivity)
                                },
                                onOpenOwnAppInfo = {
                                    SystemActions.openOwnAppInfo(this@MainActivity)
                                },
                                onOpenOverlaySettings = {
                                    SystemActions.openOverlayPermissionSettings(this@MainActivity)
                                },
                                onRequestNotificationPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                onCancelActiveTimer = viewModel::cancelActiveTimer,
                                onSetMindChallengeEnabled = viewModel::setMindChallengeEnabled,
                                onSelectMindChallengeDifficulty = viewModel::setMindChallengeDifficulty,
                                onToggleMindChallengeCategory = viewModel::toggleMindChallengeCategory,
                                onStartPracticeChallenge = viewModel::startPracticeChallenge,
                                onSetAutoOpenKeyboard = viewModel::setAutoOpenKeyboard,
                                onSetAutoLaunchSingleMatch = viewModel::setAutoLaunchSingleMatch,
                                onSetShowPrivateSpace = viewModel::setShowPrivateSpace,
                                onOpenDefaultHome = {
                                    if (!uiState.isDefaultHome) {
                                        val launched = runCatching {
                                            roleRequestLauncher.launch(
                                                SystemActions.createDefaultHomeIntent(this@MainActivity),
                                            )
                                            true
                                        }.getOrDefault(false)
                                        if (!launched) {
                                            SystemActions.openHomeSettings(this@MainActivity)
                                        }
                                    } else {
                                        SystemActions.openHomeSettings(this@MainActivity)
                                    }
                                },
                                onOpenDigitalWellbeing = { SystemActions.openDigitalWellbeing(this@MainActivity) },
                                onOpenDeviceSettings = { SystemActions.openDeviceSettings(this@MainActivity) },
                            )
                        }

                        LauncherDestination.TIMED_APPS -> {
                            TimedAppsScreen(
                                state = uiState,
                                onBack = viewModel::closeTimedAppsSettings,
                                onToggleTimedApp = viewModel::toggleTimedApp,
                                onClearAll = viewModel::clearTimedApps,
                                onOpenAppGuardSettings = {
                                    SystemActions.openAccessibilitySettings(this@MainActivity)
                                },
                                onOpenOverlaySettings = {
                                    SystemActions.openOverlayPermissionSettings(this@MainActivity)
                                },
                            )
                        }
                    }

                    val selectedApp = uiState.selectedAppForSheet
                    if (selectedApp != null) {
                        AppActionSheet(
                            entry = selectedApp,
                            isSelectedNoteApp = uiState.settings.noteAppKey == selectedApp.key,
                            isTimedApp = selectedApp.key in uiState.settings.timedApps,
                            shortcuts = uiState.selectedAppShortcuts,
                            onDismiss = viewModel::dismissAppMenu,
                            onSetAsNoteApp = { viewModel.setNoteAppFromSheet(selectedApp) },
                            onToggleTimedApp = { viewModel.toggleTimedApp(selectedApp) },
                            onLaunchShortcut = viewModel::launchShortcut,
                            onOpenAppInfo = { viewModel.openAppInfo(selectedApp) },
                            onUninstall = { viewModel.uninstallApp(selectedApp) },
                        )
                    }

                    if (uiState.showNoteAppPicker) {
                        NoteAppPickerSheet(
                            apps = uiState.appsState.regularApps,
                            selectedKey = uiState.settings.noteAppKey,
                            onSelect = viewModel::selectNoteApp,
                            onClear = if (uiState.destination == LauncherDestination.SETTINGS) {
                                viewModel::clearNoteApp
                            } else {
                                null
                            },
                            onDismiss = viewModel::dismissNoteAppPicker,
                        )
                    }

                    val pendingTimer = uiState.pendingTimerLaunch
                    if (pendingTimer != null) {
                        val activeTimer = uiState.activeTimer
                        val activeRemainingText = if (activeTimer != null &&
                            activeTimer.appKey == pendingTimer.appEntry.key
                        ) {
                            val remaining = AppTimerPolicy.remainingMillis(
                                endElapsedRealtimeMillis = activeTimer.endElapsedRealtimeMillis,
                                nowElapsedRealtimeMillis = SystemClock.elapsedRealtime(),
                            )
                            if (remaining > 0L) AppTimerPolicy.formatRemaining(remaining) else null
                        } else {
                            null
                        }
                        AppTimerPromptSheet(
                            appLabel = pendingTimer.appEntry.label,
                            canDrawOverlays = uiState.canDrawOverlays,
                            activeTimerRemainingText = activeRemainingText,
                            onSelectMinutes = viewModel::confirmTimerDuration,
                            onContinueActive = viewModel::continueActiveTimer,
                            onGrantOverlayPermission = {
                                SystemActions.openOverlayPermissionSettings(this@MainActivity)
                            },
                            onDismiss = viewModel::dismissTimerPrompt,
                        )
                    }

                    val expiredAppLabel = uiState.expiredTimerAppLabel
                    if (expiredAppLabel != null) {
                        TimerExpiredSheet(
                            appLabel = expiredAppLabel,
                            onDismiss = viewModel::dismissExpiredTimerBanner,
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        WindowCompat.getInsetsController(window, window.decorView)
            .hide(WindowInsetsCompat.Type.ime())
        if (!handleIncomingIntent(intent)) {
            viewModel.returnHome()
        }
    }

    private fun handleIncomingIntent(intent: Intent?): Boolean {
        val interceptedPackage = intent?.getStringExtra(FocusAppGuardService.EXTRA_INTERCEPT_PACKAGE)
            ?.takeIf { it.isNotBlank() }
        if (interceptedPackage != null) {
            intent.removeExtra(FocusAppGuardService.EXTRA_INTERCEPT_PACKAGE)
            viewModel.onInterceptedTimedPackage(interceptedPackage)
            return true
        }

        val expiredLabel = intent?.getStringExtra(AppTimerService.EXTRA_EXPIRED_APP_LABEL)
            ?.takeIf { it.isNotBlank() }
            ?: return false
        intent.removeExtra(AppTimerService.EXTRA_EXPIRED_APP_LABEL)
        viewModel.onTimerExpiredBanner(expiredLabel)
        return true
    }
}
