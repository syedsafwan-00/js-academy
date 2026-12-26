package com.jsacademy.app.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jsacademy.app.domain.model.ThemeMode
import com.jsacademy.app.domain.model.UserPreferences
import com.jsacademy.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "jsacademy_prefs")

class UserPreferencesDataStore(
    private val context: Context
) : PreferencesRepository {

    private object Keys {
        val LEARNER_NAME = stringPreferencesKey("learner_name")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BEGINNER_MODE = booleanPreferencesKey("beginner_mode")
        val DAILY_GOAL_XP = intPreferencesKey("daily_goal_xp")
        val EDITOR_FONT_SIZE = intPreferencesKey("editor_font_size")
        val EDITOR_TAB_SPACES = intPreferencesKey("editor_tab_spaces")
        val AUTO_CLOSE_BRACKETS = booleanPreferencesKey("auto_close_brackets")
        val EXECUTION_TIMEOUT_MS = longPreferencesKey("execution_timeout_ms")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ASSISTANT_ENDPOINT_URL = stringPreferencesKey("assistant_endpoint_url")
        val SEEDED_CONTENT_VERSION = intPreferencesKey("seeded_content_version")
    }

    override val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { raw ->
            runCatching { ThemeMode.valueOf(raw) }.getOrNull()
        } ?: ThemeMode.DARK
        UserPreferences(
            learnerName = prefs[Keys.LEARNER_NAME] ?: "Developer",
            themeMode = theme,
            beginnerMode = prefs[Keys.BEGINNER_MODE] ?: true,
            dailyGoalXp = prefs[Keys.DAILY_GOAL_XP] ?: 150,
            editorFontSizeSp = prefs[Keys.EDITOR_FONT_SIZE] ?: 14,
            editorTabSpaces = prefs[Keys.EDITOR_TAB_SPACES] ?: 2,
            autoCloseBrackets = prefs[Keys.AUTO_CLOSE_BRACKETS] ?: true,
            executionTimeoutMs = prefs[Keys.EXECUTION_TIMEOUT_MS] ?: 2000L,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            assistantEndpointUrl = prefs[Keys.ASSISTANT_ENDPOINT_URL] ?: "",
            seededContentVersion = prefs[Keys.SEEDED_CONTENT_VERSION] ?: 0
        )
    }

    override suspend fun setLearnerName(name: String) {
        val cleaned = name.trim().take(40).ifBlank { "Developer" }
        context.dataStore.edit { it[Keys.LEARNER_NAME] = cleaned }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setBeginnerMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BEGINNER_MODE] = enabled }
    }

    override suspend fun setDailyGoalXp(xp: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_XP] = xp.coerceIn(50, 1000) }
    }

    override suspend fun setEditorFontSize(sp: Int) {
        context.dataStore.edit { it[Keys.EDITOR_FONT_SIZE] = sp.coerceIn(11, 22) }
    }

    override suspend fun setEditorTabSpaces(spaces: Int) {
        context.dataStore.edit { it[Keys.EDITOR_TAB_SPACES] = spaces.coerceIn(2, 4) }
    }

    override suspend fun setAutoCloseBrackets(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_CLOSE_BRACKETS] = enabled }
    }

    override suspend fun setExecutionTimeoutMs(timeoutMs: Long) {
        context.dataStore.edit { it[Keys.EXECUTION_TIMEOUT_MS] = timeoutMs.coerceIn(500L, 5000L) }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    override suspend fun setAssistantEndpointUrl(url: String) {
        val trimmed = url.trim()
        // Only allow HTTPS endpoints when an optional external assistant backend is configured
        val safeUrl = if (trimmed.isEmpty() || trimmed.startsWith("https://")) trimmed else ""
        context.dataStore.edit { it[Keys.ASSISTANT_ENDPOINT_URL] = safeUrl }
    }

    override suspend fun setSeededContentVersion(version: Int) {
        context.dataStore.edit { it[Keys.SEEDED_CONTENT_VERSION] = version }
    }
}
