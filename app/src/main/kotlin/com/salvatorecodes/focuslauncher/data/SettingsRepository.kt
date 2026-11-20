package com.salvatorecodes.focuslauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.salvatorecodes.focuslauncher.model.AppKey
import com.salvatorecodes.focuslauncher.model.LauncherSettings
import com.salvatorecodes.focuslauncher.model.MAX_PINNED_APPS
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.model.TextScale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.focusDataStore: DataStore<Preferences> by preferencesDataStore(name = "focus_settings")

object PinnedAppsOrder {
    fun parse(raw: String?): List<AppKey> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw
            .lineSequence()
            .mapNotNull { AppKey.parse(it) }
            .distinct()
            .take(MAX_PINNED_APPS)
            .toList()
    }

    fun serialize(keys: List<AppKey>): String =
        keys.distinct().take(MAX_PINNED_APPS).joinToString("\n") { it.serialize() }

    fun pin(current: List<AppKey>, key: AppKey): List<AppKey> {
        if (key in current || current.size >= MAX_PINNED_APPS) return current
        return current + key
    }

    fun unpin(current: List<AppKey>, key: AppKey): List<AppKey> =
        current.filterNot { it == key }

    fun move(current: List<AppKey>, key: AppKey, delta: Int): List<AppKey> {
        val index = current.indexOf(key)
        if (index < 0 || delta == 0) return current
        val target = (index + delta).coerceIn(0, current.lastIndex)
        if (target == index) return current
        val updated = current.toMutableList()
        val item = updated.removeAt(index)
        updated.add(target, item)
        return updated
    }
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val PINNED_APPS = stringPreferencesKey("pinned_apps")
        val THEME = stringPreferencesKey("theme")
        val TEXT_SCALE = stringPreferencesKey("text_scale")
        val AUTO_OPEN_KEYBOARD = booleanPreferencesKey("auto_open_keyboard")
        val AUTO_LAUNCH_SINGLE_MATCH = booleanPreferencesKey("auto_launch_single_match")
        val SHOW_USAGE_STATS = booleanPreferencesKey("show_usage_stats")
        val SHOW_BOTTOM_ACTIONS = booleanPreferencesKey("show_bottom_actions")
        val ENABLE_SIDE_SWIPES = booleanPreferencesKey("enable_side_swipes")
        val SHOW_BATTERY = booleanPreferencesKey("show_battery")
        val SHOW_PRIVATE_SPACE = booleanPreferencesKey("show_private_space")
    }

    val settingsFlow: Flow<LauncherSettings> = context.focusDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            LauncherSettings(
                pinnedApps = PinnedAppsOrder.parse(prefs[Keys.PINNED_APPS]),
                theme = prefs[Keys.THEME]?.let { name ->
                    MonochromeTheme.entries.firstOrNull { it.name == name }
                } ?: MonochromeTheme.OLED_BLACK,
                textScale = prefs[Keys.TEXT_SCALE]?.let { name ->
                    TextScale.entries.firstOrNull { it.name == name }
                } ?: TextScale.STANDARD,
                autoOpenKeyboard = prefs[Keys.AUTO_OPEN_KEYBOARD] ?: true,
                autoLaunchSingleMatch = prefs[Keys.AUTO_LAUNCH_SINGLE_MATCH] ?: false,
                showUsageStats = prefs[Keys.SHOW_USAGE_STATS] ?: true,
                showBottomActions = prefs[Keys.SHOW_BOTTOM_ACTIONS] ?: true,
                enableSideSwipes = prefs[Keys.ENABLE_SIDE_SWIPES] ?: true,
                showBattery = prefs[Keys.SHOW_BATTERY] ?: true,
                showPrivateSpace = prefs[Keys.SHOW_PRIVATE_SPACE] ?: true,
            )
        }

    suspend fun pinApp(key: AppKey) {
        updatePinned { current -> PinnedAppsOrder.pin(current, key) }
    }

    suspend fun unpinApp(key: AppKey) {
        updatePinned { current -> PinnedAppsOrder.unpin(current, key) }
    }

    suspend fun movePinnedApp(key: AppKey, delta: Int) {
        updatePinned { current -> PinnedAppsOrder.move(current, key, delta) }
    }

    suspend fun setTheme(theme: MonochromeTheme) {
        context.focusDataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setTextScale(scale: TextScale) {
        context.focusDataStore.edit { it[Keys.TEXT_SCALE] = scale.name }
    }

    suspend fun setAutoOpenKeyboard(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.AUTO_OPEN_KEYBOARD] = enabled }
    }

    suspend fun setAutoLaunchSingleMatch(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.AUTO_LAUNCH_SINGLE_MATCH] = enabled }
    }

    suspend fun setShowUsageStats(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.SHOW_USAGE_STATS] = enabled }
    }

    suspend fun setShowBottomActions(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.SHOW_BOTTOM_ACTIONS] = enabled }
    }

    suspend fun setEnableSideSwipes(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.ENABLE_SIDE_SWIPES] = enabled }
    }

    suspend fun setShowBattery(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.SHOW_BATTERY] = enabled }
    }

    suspend fun setShowPrivateSpace(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.SHOW_PRIVATE_SPACE] = enabled }
    }

    private suspend fun updatePinned(transform: (List<AppKey>) -> List<AppKey>) {
        context.focusDataStore.edit { prefs ->
            val current = PinnedAppsOrder.parse(prefs[Keys.PINNED_APPS])
            val updated = transform(current)
            prefs[Keys.PINNED_APPS] = PinnedAppsOrder.serialize(updated)
        }
    }
}
