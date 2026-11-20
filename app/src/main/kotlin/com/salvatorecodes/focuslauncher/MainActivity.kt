package com.salvatorecodes.focuslauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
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
import com.salvatorecodes.focuslauncher.ui.components.NoteAppPickerSheet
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
            flashlightController = container.flashlightController,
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
            val flashlightController = (application as FocusApplication).container.flashlightController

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
                    when (event) {
                        Lifecycle.Event.ON_START -> flashlightController.start()
                        Lifecycle.Event.ON_RESUME -> viewModel.refreshSystemState()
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
                    flashlightController.stop()
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    runCatching { unregisterReceiver(timeReceiver) }
                }
            }

            BackHandler(enabled = true) {
                when {
                    uiState.showNoteAppPicker -> viewModel.dismissNoteAppPicker()
                    uiState.selectedAppForSheet != null -> viewModel.dismissAppMenu()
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
                when (uiState.destination) {
                    LauncherDestination.HOME -> {
                        HomeScreen(
                            state = uiState,
                            onOpenDrawer = viewModel::openDrawer,
                            onOpenGoogle = { SystemActions.openGoogle(this@MainActivity) },
                            onOpenNoteApp = viewModel::onSwipeLeftToRight,
                            onOpenSettings = viewModel::openSettings,
                            onOpenClock = { SystemActions.openClock(this@MainActivity) },
                            onOpenCalendar = { SystemActions.openCalendar(this@MainActivity) },
                            onToggleFlashlight = viewModel::toggleFlashlight,
                            onOpenCamera = { SystemActions.openCamera(this@MainActivity) },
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
                }

                val selectedApp = uiState.selectedAppForSheet
                if (selectedApp != null) {
                    AppActionSheet(
                        entry = selectedApp,
                        isSelectedNoteApp = uiState.settings.noteAppKey == selectedApp.key,
                        shortcuts = uiState.selectedAppShortcuts,
                        onDismiss = viewModel::dismissAppMenu,
                        onSetAsNoteApp = { viewModel.setNoteAppFromSheet(selectedApp) },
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
}
