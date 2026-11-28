package com.salvatorecodes.focuslauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.salvatorecodes.focuslauncher.challenge.ChallengeCategory
import com.salvatorecodes.focuslauncher.challenge.ChallengeDifficulty
import com.salvatorecodes.focuslauncher.model.AppKey
import com.salvatorecodes.focuslauncher.model.LauncherSettings
import com.salvatorecodes.focuslauncher.model.MonochromeTheme
import com.salvatorecodes.focuslauncher.model.TextScale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.focusDataStore: DataStore<Preferences> by preferencesDataStore(name = "focus_settings")

object TimedAppsCodec {
    fun parse(raw: String?): Set<AppKey> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw
            .lineSequence()
            .mapNotNull { AppKey.parse(it) }
            .toSet()
    }

    fun serialize(keys: Set<AppKey>): String =
        keys
            .map { it.serialize() }
            .sorted()
            .joinToString("\n")

    fun toggle(current: Set<AppKey>, key: AppKey): Set<AppKey> =
        if (key in current) current - key else current + key
}

object MindChallengeCategoriesCodec {
    fun parse(raw: String?): Set<ChallengeCategory> {
        if (raw.isNullOrBlank()) return ChallengeCategory.entries.toSet()
        val parsed = raw
            .split(',')
            .mapNotNull { token ->
                ChallengeCategory.entries.firstOrNull { it.name == token.trim() }
            }
            .toSet()
        return parsed.ifEmpty { ChallengeCategory.entries.toSet() }
    }

    fun serialize(categories: Set<ChallengeCategory>): String =
        categories
            .map { it.name }
            .sorted()
            .joinToString(",")

    fun toggle(
        current: Set<ChallengeCategory>,
        category: ChallengeCategory,
    ): Set<ChallengeCategory> {
        val base = current.ifEmpty { ChallengeCategory.entries.toSet() }
        return if (category in base) {
            if (base.size <= 1) base else base - category
        } else {
            base + category
        }
    }
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val TEXT_SCALE = stringPreferencesKey("text_scale")
        val AUTO_OPEN_KEYBOARD = booleanPreferencesKey("auto_open_keyboard")
        val AUTO_LAUNCH_SINGLE_MATCH = booleanPreferencesKey("auto_launch_single_match")
        val SHOW_PRIVATE_SPACE = booleanPreferencesKey("show_private_space")
        val NOTE_APP_KEY = stringPreferencesKey("note_app_key")
        val TIMED_APPS = stringPreferencesKey("timed_apps")
        val MIND_CHALLENGE_ENABLED = booleanPreferencesKey("mind_challenge_enabled")
        val MIND_CHALLENGE_DIFFICULTY = stringPreferencesKey("mind_challenge_difficulty")
        val MIND_CHALLENGE_CATEGORIES = stringPreferencesKey("mind_challenge_categories")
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
                theme = prefs[Keys.THEME]?.let { name ->
                    MonochromeTheme.entries.firstOrNull { it.name == name }
                } ?: MonochromeTheme.OLED_BLACK,
                textScale = prefs[Keys.TEXT_SCALE]?.let { name ->
                    TextScale.entries.firstOrNull { it.name == name }
                } ?: TextScale.STANDARD,
                autoOpenKeyboard = prefs[Keys.AUTO_OPEN_KEYBOARD] ?: true,
                autoLaunchSingleMatch = prefs[Keys.AUTO_LAUNCH_SINGLE_MATCH] ?: false,
                showPrivateSpace = prefs[Keys.SHOW_PRIVATE_SPACE] ?: false,
                noteAppKey = prefs[Keys.NOTE_APP_KEY]?.let { AppKey.parse(it) },
                timedApps = TimedAppsCodec.parse(prefs[Keys.TIMED_APPS]),
                mindChallengeEnabled = prefs[Keys.MIND_CHALLENGE_ENABLED] ?: true,
                mindChallengeDifficulty = prefs[Keys.MIND_CHALLENGE_DIFFICULTY]?.let { name ->
                    ChallengeDifficulty.entries.firstOrNull { it.name == name }
                } ?: ChallengeDifficulty.MEDIUM,
                mindChallengeCategories = MindChallengeCategoriesCodec.parse(
                    prefs[Keys.MIND_CHALLENGE_CATEGORIES],
                ),
            )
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

    suspend fun setShowPrivateSpace(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.SHOW_PRIVATE_SPACE] = enabled }
    }

    suspend fun setNoteApp(key: AppKey?) {
        context.focusDataStore.edit { prefs ->
            if (key == null) {
                prefs.remove(Keys.NOTE_APP_KEY)
            } else {
                prefs[Keys.NOTE_APP_KEY] = key.serialize()
            }
        }
    }

    suspend fun toggleTimedApp(key: AppKey) {
        context.focusDataStore.edit { prefs ->
            val current = TimedAppsCodec.parse(prefs[Keys.TIMED_APPS])
            val updated = TimedAppsCodec.toggle(current, key)
            prefs[Keys.TIMED_APPS] = TimedAppsCodec.serialize(updated)
        }
    }

    suspend fun setTimedAppEnabled(key: AppKey, enabled: Boolean) {
        context.focusDataStore.edit { prefs ->
            val current = TimedAppsCodec.parse(prefs[Keys.TIMED_APPS])
            val updated = if (enabled) current + key else current - key
            prefs[Keys.TIMED_APPS] = TimedAppsCodec.serialize(updated)
        }
    }

    suspend fun clearTimedApps() {
        context.focusDataStore.edit { prefs ->
            prefs.remove(Keys.TIMED_APPS)
        }
    }

    suspend fun setMindChallengeEnabled(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.MIND_CHALLENGE_ENABLED] = enabled }
    }

    suspend fun setMindChallengeDifficulty(difficulty: ChallengeDifficulty) {
        context.focusDataStore.edit { it[Keys.MIND_CHALLENGE_DIFFICULTY] = difficulty.name }
    }

    suspend fun toggleMindChallengeCategory(category: ChallengeCategory) {
        context.focusDataStore.edit { prefs ->
            val current = MindChallengeCategoriesCodec.parse(prefs[Keys.MIND_CHALLENGE_CATEGORIES])
            val updated = MindChallengeCategoriesCodec.toggle(current, category)
            prefs[Keys.MIND_CHALLENGE_CATEGORIES] = MindChallengeCategoriesCodec.serialize(updated)
        }
    }
}
