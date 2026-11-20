package com.salvatorecodes.focuslauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.BatteryManager
import android.os.Bundle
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
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.ui.LauncherDestination
import com.salvatorecodes.focuslauncher.ui.LauncherViewModel
import com.salvatorecodes.focuslauncher.ui.components.AppActionSheet
import com.salvatorecodes.focuslauncher.ui.screens.AppDrawerScreen
import com.salvatorecodes.focuslauncher.ui.screens.HomeScreen
import com.salvatorecodes.focuslauncher.ui.screens.SettingsScreen
import com.salvatorecodes.focuslauncher.ui.theme.FocusTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels {
        val container = (application as FocusApplication).container
        LauncherViewModel.Factory(
            appContext = applicationContext,
            appRepository = container.appRepository,
            settingsRepository = container.settingsRepository,
            usageStatsRepository = container.usageStatsRepository,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current

            val roleRequestLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult(),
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
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshSystemState()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)

                val systemReceiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        val battery = intent?.takeIf { it.action == Intent.ACTION_BATTERY_CHANGED }
                            ?.let(::extractBatteryPercent)
                        viewModel.updateTimeAndBattery(
                            timeMillis = System.currentTimeMillis(),
                            batteryPercent = battery,
                        )
                    }
                }
                val filter = IntentFilter().apply {
                    addAction(Intent.ACTION_TIME_TICK)
                    addAction(Intent.ACTION_TIME_CHANGED)
                    addAction(Intent.ACTION_TIMEZONE_CHANGED)
                    addAction(Intent.ACTION_BATTERY_CHANGED)
                }
                val stickyBattery = ContextCompat.registerReceiver(
                    this@MainActivity,
                    systemReceiver,
                    filter,
                    ContextCompat.RECEIVER_EXPORTED,
                )
                stickyBattery?.let(::extractBatteryPercent)?.let { pct ->
                    viewModel.updateTimeAndBattery(System.currentTimeMillis(), pct)
                }

                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    runCatching { unregisterReceiver(systemReceiver) }
                }
            }

            BackHandler(enabled = true) {
                when (uiState.destination) {
                    LauncherDestination.SETTINGS -> viewModel.closeSettings()
                    LauncherDestination.DRAWER -> {
                        if (uiState.searchQuery.isNotEmpty()) {
                            viewModel.onSearchQueryChange("")
                        } else {
                            viewModel.returnHome()
                        }
                    }

                    LauncherDestination.HOME -> Unit
                }
            }

            FocusTheme(
                theme = uiState.settings.theme,
                textScale = uiState.settings.textScale,
            ) {
                when (uiState.destination) {
                    LauncherDestination.HOME -> {
                        HomeScreen(
                            state = uiState,
                            onOpenDrawer = viewModel::openDrawer,
                            onOpenSettings = viewModel::openSettings,
                            onLaunchApp = viewModel::launchApp,
                            onOpenAppMenu = viewModel::openAppMenu,
                            onOpenClock = { SystemActions.openClock(this@MainActivity) },
                            onOpenCalendar = { SystemActions.openCalendar(this@MainActivity) },
                            onOpenDialer = { SystemActions.openDialer(this@MainActivity) },
                            onOpenCamera = { SystemActions.openCamera(this@MainActivity) },
                            onOpenDigitalWellbeing = { SystemActions.openDigitalWellbeing(this@MainActivity) },
                            onOpenUsageAccess = { SystemActions.openUsageAccessSettings(this@MainActivity) },
                            onRequestDefaultHome = {
                                val launched = runCatching {
                                    roleRequestLauncher.launch(
                                        SystemActions.createDefaultHomeIntent(this@MainActivity),
                                    )
                                    true
                                }.getOrDefault(false)
                                if (!launched) {
                                    SystemActions.openHomeSettings(this@MainActivity)
                                }
                            },
                            onDismissDefaultHomePrompt = viewModel::dismissDefaultHomePrompt,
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
                            onSetShowBattery = viewModel::setShowBattery,
                            onSetAutoOpenKeyboard = viewModel::setAutoOpenKeyboard,
                            onSetAutoLaunchSingleMatch = viewModel::setAutoLaunchSingleMatch,
                            onSetShowPrivateSpace = viewModel::setShowPrivateSpace,
                            onSetShowUsageStats = viewModel::setShowUsageStats,
                            onOpenUsageAccess = { SystemActions.openUsageAccessSettings(this@MainActivity) },
                            onSetShowBottomActions = viewModel::setShowBottomActions,
                            onSetEnableSideSwipes = viewModel::setEnableSideSwipes,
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
                }

                val selectedApp = uiState.selectedAppForSheet
                if (selectedApp != null) {
                    AppActionSheet(
                        entry = selectedApp,
                        pinnedKeys = uiState.settings.pinnedApps,
                        shortcuts = uiState.selectedAppShortcuts,
                        onDismiss = viewModel::dismissAppMenu,
                        onTogglePin = { viewModel.togglePin(selectedApp) },
                        onMoveUp = { viewModel.movePinnedApp(selectedApp, -1) },
                        onMoveDown = { viewModel.movePinnedApp(selectedApp, 1) },
                        onLaunchShortcut = viewModel::launchShortcut,
                        onOpenAppInfo = { viewModel.openAppInfo(selectedApp) },
                        onUninstall = { viewModel.uninstallApp(selectedApp) },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        WindowCompat.getInsetsController(window, window.decorView)
            .hide(WindowInsetsCompat.Type.ime())
        viewModel.returnHome()
    }

    private fun extractBatteryPercent(intent: Intent): Int? {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) return null
        return ((level * 100f) / scale).toInt().coerceIn(0, 100)
    }
}
