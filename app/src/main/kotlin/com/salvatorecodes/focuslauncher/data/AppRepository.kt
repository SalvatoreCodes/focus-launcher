package com.salvatorecodes.focuslauncher.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.content.pm.ShortcutInfo
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.core.content.ContextCompat
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.AppKey
import com.salvatorecodes.focuslauncher.model.AppShortcutEntry
import com.salvatorecodes.focuslauncher.model.InstalledAppsState
import com.salvatorecodes.focuslauncher.model.ProfileType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Collator

class AppRepository(private val context: Context) {

    private val appContext = context.applicationContext
    private val launcherApps = appContext.getSystemService(LauncherApps::class.java)
    private val userManager = appContext.getSystemService(UserManager::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _appsState = MutableStateFlow(InstalledAppsState())
    val appsState: StateFlow<InstalledAppsState> = _appsState.asStateFlow()

    private val launcherCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String?, user: UserHandle?) {
            refreshAsync()
        }

        override fun onPackageAdded(packageName: String?, user: UserHandle?) {
            refreshAsync()
        }

        override fun onPackageChanged(packageName: String?, user: UserHandle?) {
            refreshAsync()
        }

        override fun onPackagesAvailable(
            packageNames: Array<out String>?,
            user: UserHandle?,
            replacing: Boolean,
        ) {
            refreshAsync()
        }

        override fun onPackagesUnavailable(
            packageNames: Array<out String>?,
            user: UserHandle?,
            replacing: Boolean,
        ) {
            refreshAsync()
        }
    }

    private val profileReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshAsync()
        }
    }

    init {
        launcherApps?.registerCallback(launcherCallback, Handler(Looper.getMainLooper()))

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_LOCALE_CHANGED)
            addAction(Intent.ACTION_MANAGED_PROFILE_AVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_ADDED)
            addAction(Intent.ACTION_MANAGED_PROFILE_REMOVED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                addAction(Intent.ACTION_PROFILE_ACCESSIBLE)
                addAction(Intent.ACTION_PROFILE_INACCESSIBLE)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                addAction(Intent.ACTION_PROFILE_AVAILABLE)
                addAction(Intent.ACTION_PROFILE_UNAVAILABLE)
            }
        }
        ContextCompat.registerReceiver(
            appContext,
            profileReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED,
        )

        refreshAsync()
    }

    fun refreshAsync() {
        scope.launch {
            refresh()
        }
    }

    suspend fun refresh() {
        val loadedState = withContext(Dispatchers.IO) { queryInstalledApps() }
        _appsState.value = loadedState
    }

    fun launchApp(entry: AppEntry): Boolean {
        val service = launcherApps ?: return false
        val component = ComponentName(entry.key.packageName, entry.key.activityName)
        return runCatching {
            service.startMainActivity(component, entry.userHandle, null, null)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(entry: AppEntry): Boolean {
        val service = launcherApps ?: return false
        val component = ComponentName(entry.key.packageName, entry.key.activityName)
        return runCatching {
            service.startAppDetailsActivity(component, entry.userHandle, null, null)
            true
        }.getOrDefault(false)
    }

    fun uninstallApp(entry: AppEntry): Boolean {
        val intent = Intent(
            Intent.ACTION_DELETE,
            Uri.parse("package:${entry.key.packageName}"),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(Intent.EXTRA_USER, entry.userHandle)
        }
        return runCatching {
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    suspend fun loadShortcuts(entry: AppEntry): List<AppShortcutEntry> = withContext(Dispatchers.IO) {
        val service = launcherApps ?: return@withContext emptyList()
        val hasPermission = runCatching { service.hasShortcutHostPermission() }.getOrDefault(false)
        if (!hasPermission) return@withContext emptyList()

        val query = LauncherApps.ShortcutQuery().apply {
            setPackage(entry.key.packageName)
            setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED,
            )
        }

        val shortcuts: List<ShortcutInfo> = runCatching {
            service.getShortcuts(query, entry.userHandle)
        }.getOrNull().orEmpty()

        shortcuts
            .asSequence()
            .filter { it.isEnabled }
            .mapNotNull { info ->
                val title = info.shortLabel?.toString()?.trim()?.takeIf { it.isNotEmpty() }
                    ?: info.longLabel?.toString()?.trim()?.takeIf { it.isNotEmpty() }
                    ?: return@mapNotNull null
                AppShortcutEntry(
                    id = info.id,
                    packageName = info.`package`,
                    shortLabel = title,
                    userHandle = info.userHandle,
                )
            }
            .distinctBy { it.id }
            .take(MAX_SHORTCUTS)
            .toList()
    }

    fun startShortcut(shortcut: AppShortcutEntry): Boolean {
        val service = launcherApps ?: return false
        return runCatching {
            service.startShortcut(
                shortcut.packageName,
                shortcut.id,
                null,
                null,
                shortcut.userHandle,
            )
            true
        }.getOrDefault(false)
    }

    fun setQuietModeEnabled(userHandle: UserHandle, enabled: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val um = userManager ?: return
        scope.launch {
            runCatching { um.requestQuietModeEnabled(enabled, userHandle) }
            refresh()
        }
    }

    fun close() {
        runCatching { launcherApps?.unregisterCallback(launcherCallback) }
        runCatching { appContext.unregisterReceiver(profileReceiver) }
        scope.cancel()
    }

    private fun queryInstalledApps(): InstalledAppsState {
        val la = launcherApps ?: return InstalledAppsState(isLoaded = true)
        val um = userManager ?: return InstalledAppsState(isLoaded = true)

        val profiles = runCatching { um.userProfiles }.getOrElse { listOf(Process.myUserHandle()) }
        val collator = Collator.getInstance().apply { strength = Collator.PRIMARY }
        val appComparator = Comparator<AppEntry> { a, b ->
            val labelCmp = collator.compare(a.label, b.label)
            if (labelCmp != 0) labelCmp else a.key.packageName.compareTo(b.key.packageName)
        }

        val regularApps = mutableListOf<AppEntry>()
        val privateApps = mutableListOf<AppEntry>()
        var workProfileHandle: UserHandle? = null
        var isWorkProfilePaused = false
        var privateProfileHandle: UserHandle? = null
        var isPrivateSpaceLocked = true

        val selfPackage = appContext.packageName

        for (profile in profiles) {
            val profileType = classifyProfile(profile, la)
            val serial = runCatching { um.getSerialNumberForUser(profile) }.getOrDefault(0L)
            val isQuiet = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                runCatching { um.isQuietModeEnabled(profile) }.getOrDefault(false)
            } else {
                false
            }

            when (profileType) {
                ProfileType.WORK -> {
                    if (workProfileHandle == null) {
                        workProfileHandle = profile
                        isWorkProfilePaused = isQuiet
                    }
                }

                ProfileType.PRIVATE -> {
                    privateProfileHandle = profile
                    isPrivateSpaceLocked = isQuiet
                }

                ProfileType.PERSONAL,
                ProfileType.CLONE,
                -> Unit
            }

            if (profileType == ProfileType.PRIVATE && isPrivateSpaceLocked) {
                // Locked Private Space apps must remain hidden and undiscoverable.
                continue
            }

            val activities = runCatching { la.getActivityList(null, profile) }.getOrNull().orEmpty()
            for (activity in activities) {
                if (activity.applicationInfo.packageName == selfPackage) continue
                val entry = toAppEntry(activity, profileType, profile, serial)
                if (profileType == ProfileType.PRIVATE) {
                    privateApps += entry
                } else {
                    regularApps += entry
                }
            }
        }

        if (regularApps.isEmpty()) {
            regularApps += queryFallbackPersonalApps(um, selfPackage)
        }

        regularApps.sortWith(appComparator)
        privateApps.sortWith(appComparator)

        return InstalledAppsState(
            regularApps = regularApps,
            workProfileHandle = workProfileHandle,
            isWorkProfilePaused = isWorkProfilePaused,
            privateProfileHandle = privateProfileHandle,
            isPrivateSpaceLocked = isPrivateSpaceLocked,
            privateApps = privateApps,
            isLoaded = true,
        )
    }

    private fun queryFallbackPersonalApps(um: UserManager, selfPackage: String): List<AppEntry> {
        val pm = appContext.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val me = Process.myUserHandle()
        val serial = runCatching { um.getSerialNumberForUser(me) }.getOrDefault(0L)
        return resolveInfos.mapNotNull { info ->
            val act = info.activityInfo ?: return@mapNotNull null
            if (act.packageName == selfPackage) return@mapNotNull null
            val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { act.packageName }
            val appFlags = act.applicationInfo.flags
            val isSystem = (appFlags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                (appFlags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
            val isSuspended = (appFlags and ApplicationInfo.FLAG_SUSPENDED) != 0
            AppEntry(
                key = AppKey(
                    packageName = act.packageName,
                    activityName = act.name,
                    userSerialNumber = serial,
                ),
                label = label,
                profileType = ProfileType.PERSONAL,
                userHandle = me,
                isSystemApp = isSystem,
                isSuspended = isSuspended,
            )
        }
    }

    private fun toAppEntry(
        activity: LauncherActivityInfo,
        profileType: ProfileType,
        userHandle: UserHandle,
        userSerial: Long,
    ): AppEntry {
        val component = activity.componentName
        val appInfo = activity.applicationInfo
        val appFlags = appInfo.flags
        val isSystem = (appFlags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
            (appFlags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
        val isSuspended = (appFlags and ApplicationInfo.FLAG_SUSPENDED) != 0
        val label = activity.label?.toString()?.trim().orEmpty().ifEmpty { component.packageName }
        return AppEntry(
            key = AppKey(
                packageName = component.packageName,
                activityName = component.className,
                userSerialNumber = userSerial,
            ),
            label = label,
            profileType = profileType,
            userHandle = userHandle,
            isSystemApp = isSystem,
            isSuspended = isSuspended,
        )
    }

    private fun classifyProfile(user: UserHandle, la: LauncherApps): ProfileType {
        if (user == Process.myUserHandle()) return ProfileType.PERSONAL
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            val userType = runCatching { la.getLauncherUserInfo(user)?.userType }.getOrNull()
            return when (userType) {
                UserManager.USER_TYPE_PROFILE_PRIVATE -> ProfileType.PRIVATE
                UserManager.USER_TYPE_PROFILE_CLONE -> ProfileType.CLONE
                else -> ProfileType.WORK
            }
        }
        return ProfileType.WORK
    }

    private companion object {
        const val MAX_SHORTCUTS = 6
    }
}
