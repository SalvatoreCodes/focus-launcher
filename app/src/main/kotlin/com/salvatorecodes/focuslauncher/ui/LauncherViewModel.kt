package com.salvatorecodes.focuslauncher.ui

import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.salvatorecodes.focuslauncher.challenge.ChallengeCategory
import com.salvatorecodes.focuslauncher.challenge.ChallengeDifficulty
import com.salvatorecodes.focuslauncher.challenge.MindChallenge
import com.salvatorecodes.focuslauncher.challenge.MindChallengeGenerator
import com.salvatorecodes.focuslauncher.data.AppRepository
import com.salvatorecodes.focuslauncher.data.AppSearchFilter
import com.salvatorecodes.focuslauncher.data.FlashlightController
import com.salvatorecodes.focuslauncher.data.FlashlightState
import com.salvatorecodes.focuslauncher.data.PrivateSpaceQuery
import com.salvatorecodes.focuslauncher.data.SearchableItem
import com.salvatorecodes.focuslauncher.data.SettingsRepository
import com.salvatorecodes.focuslauncher.data.SystemActions
import com.salvatorecodes.focuslauncher.guard.AppGuardService
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.AppKey
import com.salvatorecodes.focuslauncher.model.AppShortcutEntry
import com.salvatorecodes.focuslauncher.model.InstalledAppsState
import com.salvatorecodes.focuslauncher.model.LauncherSettings
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.model.TextScale
import com.salvatorecodes.focuslauncher.timer.ActiveAppTimer
import com.salvatorecodes.focuslauncher.timer.AppTimerManager
import com.salvatorecodes.focuslauncher.timer.AppTimerPolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LauncherDestination {
    HOME,
    DRAWER,
    SETTINGS,
    TIMED_APPS,
}

sealed interface PendingTimerLaunch {
    val appEntry: AppEntry

    data class App(val entry: AppEntry) : PendingTimerLaunch {
        override val appEntry: AppEntry get() = entry
    }

    data class Shortcut(
        val shortcut: AppShortcutEntry,
        val parentEntry: AppEntry,
    ) : PendingTimerLaunch {
        override val appEntry: AppEntry get() = parentEntry
    }
}

data class ChallengeSession(
    val challenge: MindChallenge,
    val targetAppLabel: String?,
    val isPractice: Boolean,
    val feedbackMessage: String? = null,
    val isPracticeSolved: Boolean = false,
)

data class LauncherUiState(
    val destination: LauncherDestination = LauncherDestination.HOME,
    val settings: LauncherSettings = LauncherSettings(),
    val appsState: InstalledAppsState = InstalledAppsState(),
    val filteredRegularApps: List<AppEntry> = emptyList(),
    val filteredPrivateApps: List<AppEntry> = emptyList(),
    val showPrivateContainer: Boolean = false,
    val searchQuery: String = "",
    val selectedAppForSheet: AppEntry? = null,
    val selectedAppShortcuts: List<AppShortcutEntry> = emptyList(),
    val noteApp: AppEntry? = null,
    val showNoteAppPicker: Boolean = false,
    val launchAfterNotePick: Boolean = false,
    val pendingTimerLaunch: PendingTimerLaunch? = null,
    val challengeSession: ChallengeSession? = null,
    val activeTimer: ActiveAppTimer? = null,
    val expiredTimerAppLabel: String? = null,
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val flashlightState: FlashlightState = FlashlightState(),
    val isDefaultHome: Boolean = true,
    val canDrawOverlays: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val hasUsageAccess: Boolean = false,
)

private data class TransientState(
    val destination: LauncherDestination = LauncherDestination.HOME,
    val settingsReturnDestination: LauncherDestination = LauncherDestination.HOME,
    val searchQuery: String = "",
    val selectedAppForSheet: AppEntry? = null,
    val selectedAppShortcuts: List<AppShortcutEntry> = emptyList(),
    val showNoteAppPicker: Boolean = false,
    val launchAfterNotePick: Boolean = false,
    val pendingTimerLaunch: PendingTimerLaunch? = null,
    val challengeSession: ChallengeSession? = null,
    val expiredTimerAppLabel: String? = null,
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val isDefaultHome: Boolean = true,
    val canDrawOverlays: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val hasUsageAccess: Boolean = false,
)

class LauncherViewModel(
    private val appContext: Context,
    private val appRepository: AppRepository,
    private val settingsRepository: SettingsRepository,
    private val flashlightController: FlashlightController,
    private val appTimerManager: AppTimerManager,
) : ViewModel() {

    private val transientState = MutableStateFlow(
        TransientState(
            isDefaultHome = SystemActions.isDefaultHomeLauncher(appContext),
            canDrawOverlays = SystemActions.canDrawOverlays(appContext),
            hasNotificationPermission = SystemActions.hasNotificationPermission(appContext),
            hasUsageAccess = SystemActions.hasUsageStatsPermission(appContext),
        ),
    )

    private var latestSettings: LauncherSettings = LauncherSettings()
    private val recentChallengeIds = ArrayDeque<String>(MAX_RECENT_CHALLENGES)
    private var pendingInterceptPackage: String? = null

    init {
        viewModelScope.launch {
            appRepository.appsState.collect { appsState ->
                val waitingPkg = pendingInterceptPackage ?: return@collect
                if (appsState.isLoaded) {
                    pendingInterceptPackage = null
                    tryTriggerIntercept(waitingPkg, appsState)
                }
            }
        }
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                AppGuardService.sync(appContext, settings.timedApps.size)
            }
        }
    }

    private val timerAndGuardFlow = combine(
        appTimerManager.activeTimer,
        appTimerManager.isAppGuardRunning,
    ) { timer, guardRunning -> timer to guardRunning }

    val uiState: StateFlow<LauncherUiState> = combine(
        transientState,
        settingsRepository.settingsFlow,
        appRepository.appsState,
        flashlightController.state,
        timerAndGuardFlow,
    ) { transient, settings, appsState, flashlightState, (activeTimer, guardRunning) ->
        latestSettings = settings

        val noteApp = settings.noteAppKey?.let { key ->
            appsState.regularApps.firstOrNull { it.key == key }
        }

        val filteredRegular = AppSearchFilter.filterAndRank(
            items = appsState.regularApps.map { SearchableItem(it, it.label) },
            rawQuery = transient.searchQuery,
        )

        val trimmed = transient.searchQuery.trim()
        val privateQuery = PrivateSpaceQuery.parsePrivateSpaceQuery(transient.searchQuery)
        val showPrivateContainer = appsState.privateProfileHandle != null &&
            (privateQuery.showPrivateSpace || (trimmed.isEmpty() && settings.showPrivateSpace))

        val filteredPrivate = if (!showPrivateContainer || appsState.isPrivateSpaceLocked) {
            emptyList()
        } else if (privateQuery.filterQuery.isEmpty()) {
            appsState.privateApps
        } else {
            AppSearchFilter.filterAndRank(
                items = appsState.privateApps.map { SearchableItem(it, it.label) },
                rawQuery = privateQuery.filterQuery,
            )
        }

        LauncherUiState(
            destination = transient.destination,
            settings = settings,
            appsState = appsState,
            filteredRegularApps = filteredRegular,
            filteredPrivateApps = filteredPrivate,
            showPrivateContainer = showPrivateContainer,
            searchQuery = transient.searchQuery,
            selectedAppForSheet = transient.selectedAppForSheet,
            selectedAppShortcuts = transient.selectedAppShortcuts,
            noteApp = noteApp,
            showNoteAppPicker = transient.showNoteAppPicker,
            launchAfterNotePick = transient.launchAfterNotePick,
            pendingTimerLaunch = transient.pendingTimerLaunch,
            challengeSession = transient.challengeSession,
            activeTimer = activeTimer,
            expiredTimerAppLabel = transient.expiredTimerAppLabel,
            currentTimeMillis = transient.currentTimeMillis,
            flashlightState = flashlightState,
            isDefaultHome = transient.isDefaultHome,
            canDrawOverlays = transient.canDrawOverlays,
            hasNotificationPermission = transient.hasNotificationPermission,
            hasUsageAccess = transient.hasUsageAccess,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(
            flashlightState = flashlightController.state.value,
            activeTimer = appTimerManager.activeTimer.value,
            isDefaultHome = transientState.value.isDefaultHome,
            canDrawOverlays = transientState.value.canDrawOverlays,
            hasNotificationPermission = transientState.value.hasNotificationPermission,
            hasUsageAccess = transientState.value.hasUsageAccess,
        ),
    )

    fun openDrawer() {
        transientState.value = transientState.value.copy(
            destination = LauncherDestination.DRAWER,
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
            showNoteAppPicker = false,
            launchAfterNotePick = false,
            pendingTimerLaunch = null,
            challengeSession = null,
        )
    }

    fun openSettings() {
        val current = transientState.value
        val returnTo = when (current.destination) {
            LauncherDestination.SETTINGS,
            LauncherDestination.TIMED_APPS,
            -> current.settingsReturnDestination
            LauncherDestination.HOME,
            LauncherDestination.DRAWER,
            -> current.destination
        }
        transientState.value = current.copy(
            destination = LauncherDestination.SETTINGS,
            settingsReturnDestination = returnTo,
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
            showNoteAppPicker = false,
            launchAfterNotePick = false,
            pendingTimerLaunch = null,
            challengeSession = null,
        )
        refreshSystemState()
    }

    fun closeSettings() {
        val current = transientState.value
        transientState.value = current.copy(
            destination = current.settingsReturnDestination,
            showNoteAppPicker = false,
            launchAfterNotePick = false,
            pendingTimerLaunch = null,
            challengeSession = null,
        )
    }

    fun openTimedAppsSettings() {
        transientState.value = transientState.value.copy(
            destination = LauncherDestination.TIMED_APPS,
        )
        refreshSystemState()
    }

    fun closeTimedAppsSettings() {
        transientState.value = transientState.value.copy(
            destination = LauncherDestination.SETTINGS,
        )
    }

    fun returnHome() {
        transientState.value = transientState.value.copy(
            destination = LauncherDestination.HOME,
            settingsReturnDestination = LauncherDestination.HOME,
            searchQuery = "",
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
            showNoteAppPicker = false,
            launchAfterNotePick = false,
            pendingTimerLaunch = null,
            challengeSession = null,
        )
    }

    fun toggleFlashlight() {
        flashlightController.toggle()
    }

    fun cancelActiveTimer() {
        appTimerManager.cancelTimer()
    }

    fun onInterceptedTimedPackage(packageName: String) {
        val normalized = packageName.trim()
        if (normalized.isEmpty()) return

        val current = transientState.value
        val alreadyPromptingSamePkg =
            (current.challengeSession != null || current.pendingTimerLaunch != null) &&
                current.pendingTimerLaunch?.appEntry?.key?.packageName == normalized
        if (alreadyPromptingSamePkg) {
            return
        }

        val appsState = appRepository.appsState.value
        if (!appsState.isLoaded) {
            pendingInterceptPackage = normalized
            return
        }
        pendingInterceptPackage = null
        tryTriggerIntercept(normalized, appsState)
    }

    private fun tryTriggerIntercept(
        packageName: String,
        appsState: InstalledAppsState,
    ) {
        val entry = appsState.regularApps.firstOrNull {
            it.key.packageName == packageName && it.key in latestSettings.timedApps
        } ?: appsState.privateApps.firstOrNull {
            it.key.packageName == packageName && it.key in latestSettings.timedApps
        } ?: appsState.regularApps.firstOrNull {
            it.key.packageName == packageName
        } ?: return

        if (entry.key !in latestSettings.timedApps || hasActiveTimerFor(entry.key)) {
            return
        }

        transientState.value = transientState.value.copy(
            destination = LauncherDestination.HOME,
            settingsReturnDestination = LauncherDestination.HOME,
            searchQuery = "",
            showNoteAppPicker = false,
            launchAfterNotePick = false,
            expiredTimerAppLabel = null,
        )
        beginTimedLaunchFlow(PendingTimerLaunch.App(entry))
    }

    fun onSwipeLeftToRight() {
        val key = latestSettings.noteAppKey
        val entry = if (key != null) {
            appRepository.appsState.value.regularApps.firstOrNull { it.key == key }
        } else {
            null
        }
        if (entry != null) {
            launchApp(entry)
            return
        }
        transientState.value = transientState.value.copy(
            showNoteAppPicker = true,
            launchAfterNotePick = true,
        )
    }

    fun openNoteAppPickerFromSettings() {
        transientState.value = transientState.value.copy(
            showNoteAppPicker = true,
            launchAfterNotePick = false,
        )
    }

    fun dismissNoteAppPicker() {
        transientState.value = transientState.value.copy(
            showNoteAppPicker = false,
            launchAfterNotePick = false,
        )
    }

    fun selectNoteApp(entry: AppEntry) {
        val shouldLaunch = transientState.value.launchAfterNotePick
        transientState.value = transientState.value.copy(
            showNoteAppPicker = false,
            launchAfterNotePick = false,
        )
        viewModelScope.launch {
            settingsRepository.setNoteApp(entry.key)
        }
        if (shouldLaunch) {
            launchApp(entry)
        }
    }

    fun clearNoteApp() {
        viewModelScope.launch {
            settingsRepository.setNoteApp(null)
        }
    }

    fun setNoteAppFromSheet(entry: AppEntry) {
        dismissAppMenu()
        viewModelScope.launch {
            settingsRepository.setNoteApp(entry.key)
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        val current = transientState.value
        val privateQuery = PrivateSpaceQuery.parsePrivateSpaceQuery(newQuery)
        val isTypingForward = newQuery.trim().length > current.searchQuery.trim().length
        transientState.value = current.copy(searchQuery = newQuery)

        if (latestSettings.autoLaunchSingleMatch &&
            !privateQuery.showPrivateSpace &&
            isTypingForward &&
            newQuery.trim().length >= 2
        ) {
            val regularMatches = AppSearchFilter.filterAndRank(
                items = appRepository.appsState.value.regularApps.map { SearchableItem(it, it.label) },
                rawQuery = newQuery,
            )
            if (regularMatches.size == 1) {
                launchApp(regularMatches.first())
            }
        }
    }

    fun launchTopSearchMatch() {
        val state = uiState.value
        val privateQuery = PrivateSpaceQuery.parsePrivateSpaceQuery(state.searchQuery)
        val target = if (privateQuery.showPrivateSpace && !state.appsState.isPrivateSpaceLocked) {
            state.filteredPrivateApps.firstOrNull() ?: state.filteredRegularApps.firstOrNull()
        } else {
            state.filteredRegularApps.firstOrNull()
        }
        if (target != null) {
            launchApp(target)
        }
    }

    fun launchApp(entry: AppEntry) {
        if (entry.key in latestSettings.timedApps) {
            beginTimedLaunchFlow(PendingTimerLaunch.App(entry))
            return
        }
        appTimerManager.cancelTimer()
        if (appRepository.launchApp(entry)) {
            returnHome()
        }
    }

    fun openAppMenu(entry: AppEntry) {
        transientState.value = transientState.value.copy(
            selectedAppForSheet = entry,
            selectedAppShortcuts = emptyList(),
        )
        viewModelScope.launch {
            val shortcuts = appRepository.loadShortcuts(entry)
            if (transientState.value.selectedAppForSheet?.key == entry.key) {
                transientState.value = transientState.value.copy(selectedAppShortcuts = shortcuts)
            }
        }
    }

    fun dismissAppMenu() {
        transientState.value = transientState.value.copy(
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
        )
    }

    fun launchShortcut(shortcut: AppShortcutEntry) {
        val parent = transientState.value.selectedAppForSheet
        if (parent != null && parent.key in latestSettings.timedApps) {
            beginTimedLaunchFlow(PendingTimerLaunch.Shortcut(shortcut, parent))
            return
        }
        appTimerManager.cancelTimer()
        if (appRepository.startShortcut(shortcut)) {
            returnHome()
        }
    }

    fun startPracticeChallenge() {
        val challenge = nextGeneratedChallenge()
        transientState.value = transientState.value.copy(
            pendingTimerLaunch = null,
            challengeSession = ChallengeSession(
                challenge = challenge,
                targetAppLabel = null,
                isPractice = true,
            ),
        )
    }

    fun nextPracticeChallenge() {
        val challenge = nextGeneratedChallenge()
        transientState.value = transientState.value.copy(
            challengeSession = ChallengeSession(
                challenge = challenge,
                targetAppLabel = null,
                isPractice = true,
            ),
        )
    }

    fun submitNumericChallengeAnswer(rawAnswer: String) {
        val session = transientState.value.challengeSession ?: return
        val numeric = session.challenge as? MindChallenge.NumericInput ?: return
        if (numeric.isCorrectNumericAnswer(rawAnswer)) {
            onChallengeSolved(session)
        } else {
            transientState.value = transientState.value.copy(
                challengeSession = session.copy(
                    feedbackMessage = "Not quite. Try again.",
                ),
            )
        }
    }

    fun submitTextChallengeAnswer(rawAnswer: String) {
        val session = transientState.value.challengeSession ?: return
        val textChallenge = session.challenge as? MindChallenge.TextInput ?: return
        if (textChallenge.isCorrectTextAnswer(rawAnswer)) {
            onChallengeSolved(session)
        } else {
            transientState.value = transientState.value.copy(
                challengeSession = session.copy(
                    feedbackMessage = "Not quite. Try again.",
                ),
            )
        }
    }

    fun submitMultipleChoiceAnswer(selectedIndex: Int) {
        val session = transientState.value.challengeSession ?: return
        val choice = session.challenge as? MindChallenge.MultipleChoice ?: return
        if (choice.isCorrectChoice(selectedIndex)) {
            onChallengeSolved(session)
        } else {
            replaceWithFreshChallenge(session, "Incorrect. Try a new exercise.")
        }
    }

    fun submitSudokuAnswer(userGrid: List<Int>) {
        val session = transientState.value.challengeSession ?: return
        val sudoku = session.challenge as? MindChallenge.Sudoku ?: return
        if (sudoku.isSolvedCorrectly(userGrid)) {
            onChallengeSolved(session)
        } else {
            transientState.value = transientState.value.copy(
                challengeSession = session.copy(
                    feedbackMessage = "Check for duplicate numbers in rows, columns, or boxes.",
                ),
            )
        }
    }

    fun submitVisualMatrixAnswer(selectedIndex: Int) {
        val session = transientState.value.challengeSession ?: return
        val matrix = session.challenge as? MindChallenge.VisualMatrix ?: return
        if (matrix.isCorrectChoice(selectedIndex)) {
            onChallengeSolved(session)
        } else {
            replaceWithFreshChallenge(session, "Incorrect. Try a new exercise.")
        }
    }

    fun submitGridMemoryAnswer(selectedCells: Set<Int>) {
        val session = transientState.value.challengeSession ?: return
        val gridMemory = session.challenge as? MindChallenge.GridMemory ?: return
        if (gridMemory.isCorrectSelection(selectedCells)) {
            onChallengeSolved(session)
        } else {
            replaceWithFreshChallenge(session, "Missed a square. Try a new exercise.")
        }
    }

    fun submitDigitMemoryAnswer(rawAnswer: String) {
        val session = transientState.value.challengeSession ?: return
        val digitMemory = session.challenge as? MindChallenge.DigitMemory ?: return
        if (digitMemory.isCorrectAnswer(rawAnswer)) {
            onChallengeSolved(session)
        } else {
            replaceWithFreshChallenge(session, "Incorrect digits. Try a new exercise.")
        }
    }

    fun dismissChallenge() {
        transientState.value = transientState.value.copy(
            challengeSession = null,
            pendingTimerLaunch = null,
        )
    }

    fun confirmTimerDuration(minutes: Int) {
        val pending = transientState.value.pendingTimerLaunch ?: return
        transientState.value = transientState.value.copy(pendingTimerLaunch = null)
        appTimerManager.startTimer(pending.appEntry, minutes)
        val launched = executePendingLaunch(pending)
        if (launched) {
            returnHome()
        } else {
            appTimerManager.cancelTimer()
        }
    }

    fun continueActiveTimer() {
        val pending = transientState.value.pendingTimerLaunch ?: return
        if (!hasActiveTimerFor(pending.appEntry.key)) {
            appTimerManager.cancelTimer()
            return
        }
        transientState.value = transientState.value.copy(pendingTimerLaunch = null)
        if (executePendingLaunch(pending)) {
            returnHome()
        }
    }

    fun dismissTimerPrompt() {
        transientState.value = transientState.value.copy(pendingTimerLaunch = null)
    }

    fun onTimerExpiredBanner(appLabel: String) {
        returnHome()
        transientState.value = transientState.value.copy(expiredTimerAppLabel = appLabel)
    }

    fun dismissExpiredTimerBanner() {
        transientState.value = transientState.value.copy(expiredTimerAppLabel = null)
    }

    fun openAppInfo(entry: AppEntry) {
        dismissAppMenu()
        appRepository.openAppInfo(entry)
    }

    fun uninstallApp(entry: AppEntry) {
        dismissAppMenu()
        appRepository.uninstallApp(entry)
    }

    fun toggleWorkProfilePause() {
        val apps = appRepository.appsState.value
        val handle = apps.workProfileHandle ?: return
        appRepository.setQuietModeEnabled(handle, !apps.isWorkProfilePaused)
    }

    fun togglePrivateSpaceLock() {
        val apps = appRepository.appsState.value
        val handle = apps.privateProfileHandle ?: return
        appRepository.setQuietModeEnabled(handle, !apps.isPrivateSpaceLocked)
    }

    fun updateTime(timeMillis: Long) {
        transientState.value = transientState.value.copy(currentTimeMillis = timeMillis)
    }

    fun refreshSystemState() {
        transientState.value = transientState.value.copy(
            currentTimeMillis = System.currentTimeMillis(),
            isDefaultHome = SystemActions.isDefaultHomeLauncher(appContext),
            canDrawOverlays = SystemActions.canDrawOverlays(appContext),
            hasNotificationPermission = SystemActions.hasNotificationPermission(appContext),
            hasUsageAccess = SystemActions.hasUsageStatsPermission(appContext),
        )
        AppGuardService.sync(appContext, latestSettings.timedApps.size)
    }

    fun setTheme(theme: MonochromeTheme) {
        viewModelScope.launch { settingsRepository.setTheme(theme) }
    }

    fun setTextScale(scale: TextScale) {
        viewModelScope.launch { settingsRepository.setTextScale(scale) }
    }

    fun setAutoOpenKeyboard(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoOpenKeyboard(enabled) }
    }

    fun setAutoLaunchSingleMatch(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoLaunchSingleMatch(enabled) }
    }

    fun setShowPrivateSpace(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowPrivateSpace(enabled) }
    }

    fun toggleTimedApp(entry: AppEntry) {
        if (appTimerManager.activeTimer.value?.appKey == entry.key &&
            entry.key in latestSettings.timedApps
        ) {
            appTimerManager.cancelTimer()
        }
        viewModelScope.launch {
            settingsRepository.toggleTimedApp(entry.key)
        }
    }

    fun clearTimedApps() {
        appTimerManager.cancelTimer()
        viewModelScope.launch {
            settingsRepository.clearTimedApps()
        }
    }

    fun setMindChallengeEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setMindChallengeEnabled(enabled) }
    }

    fun setMindChallengeDifficulty(difficulty: ChallengeDifficulty) {
        viewModelScope.launch { settingsRepository.setMindChallengeDifficulty(difficulty) }
    }

    fun toggleMindChallengeCategory(category: ChallengeCategory) {
        viewModelScope.launch { settingsRepository.toggleMindChallengeCategory(category) }
    }

    private fun beginTimedLaunchFlow(pending: PendingTimerLaunch) {
        val shouldChallenge = latestSettings.mindChallengeEnabled &&
            !hasActiveTimerFor(pending.appEntry.key)
        val challengeSession = if (shouldChallenge) {
            ChallengeSession(
                challenge = nextGeneratedChallenge(),
                targetAppLabel = pending.appEntry.label,
                isPractice = false,
            )
        } else {
            null
        }
        transientState.value = transientState.value.copy(
            selectedAppForSheet = null,
            selectedAppShortcuts = emptyList(),
            pendingTimerLaunch = pending,
            challengeSession = challengeSession,
        )
        refreshSystemState()
    }

    private fun replaceWithFreshChallenge(
        session: ChallengeSession,
        message: String,
    ) {
        val replacement = nextGeneratedChallenge()
        transientState.value = transientState.value.copy(
            challengeSession = session.copy(
                challenge = replacement,
                feedbackMessage = message,
            ),
        )
    }

    private fun onChallengeSolved(session: ChallengeSession) {
        if (session.isPractice) {
            transientState.value = transientState.value.copy(
                challengeSession = session.copy(
                    feedbackMessage = null,
                    isPracticeSolved = true,
                ),
            )
        } else {
            // Clearing challengeSession while keeping pendingTimerLaunch opens AppTimerPromptSheet.
            transientState.value = transientState.value.copy(
                challengeSession = null,
            )
        }
    }

    private fun hasActiveTimerFor(key: AppKey): Boolean {
        val active = appTimerManager.activeTimer.value ?: return false
        return active.appKey == key &&
            AppTimerPolicy.remainingMillis(active.endElapsedRealtimeMillis, SystemClock.elapsedRealtime()) > 0L
    }

    private fun nextGeneratedChallenge(): MindChallenge {
        val challenge = MindChallengeGenerator.generate(
            difficulty = latestSettings.mindChallengeDifficulty,
            enabledCategories = latestSettings.mindChallengeCategories,
            avoidIds = recentChallengeIds.toSet(),
        )
        if (recentChallengeIds.size >= MAX_RECENT_CHALLENGES) {
            recentChallengeIds.removeFirst()
        }
        recentChallengeIds.addLast(challenge.id)
        return challenge
    }

    private fun executePendingLaunch(pending: PendingTimerLaunch): Boolean = when (pending) {
        is PendingTimerLaunch.App -> appRepository.launchApp(pending.entry)
        is PendingTimerLaunch.Shortcut -> appRepository.startShortcut(pending.shortcut)
    }

    class Factory(
        private val appContext: Context,
        private val appRepository: AppRepository,
        private val settingsRepository: SettingsRepository,
        private val flashlightController: FlashlightController,
        private val appTimerManager: AppTimerManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LauncherViewModel(
                appContext = appContext,
                appRepository = appRepository,
                settingsRepository = settingsRepository,
                flashlightController = flashlightController,
                appTimerManager = appTimerManager,
            ) as T
        }
    }

    private companion object {
        const val MAX_RECENT_CHALLENGES = 20
    }
}
