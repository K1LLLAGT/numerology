package net.k1lllagt.numerology.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

data class UserPrefs(
    val onboardingDone: Boolean = false,
    val theme: String = "SYSTEM",           // AppTheme.name
    val defaultSystem: String = "PYTHAGOREAN",
    val defaultYRule: String = "AUTO",
    val notificationsEnabled: Boolean = false,
    val notificationHour: Int = 8,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE       = booleanPreferencesKey("onboarding_done")
        val THEME                 = stringPreferencesKey("theme")
        val DEFAULT_SYSTEM        = stringPreferencesKey("default_system")
        val DEFAULT_Y_RULE        = stringPreferencesKey("default_y_rule")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val NOTIFICATION_HOUR     = stringPreferencesKey("notification_hour")
    }

    val userPrefs: Flow<UserPrefs> = context.dataStore.data.map { p ->
        UserPrefs(
            onboardingDone       = p[Keys.ONBOARDING_DONE] ?: false,
            theme                = p[Keys.THEME] ?: "SYSTEM",
            defaultSystem        = p[Keys.DEFAULT_SYSTEM] ?: "PYTHAGOREAN",
            defaultYRule         = p[Keys.DEFAULT_Y_RULE] ?: "AUTO",
            notificationsEnabled = p[Keys.NOTIFICATIONS_ENABLED] ?: false,
            notificationHour     = p[Keys.NOTIFICATION_HOUR]?.toIntOrNull() ?: 8,
        )
    }

    suspend fun setOnboardingDone() {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = true }
    }

    suspend fun setTheme(theme: String) {
        context.dataStore.edit { it[Keys.THEME] = theme }
    }

    suspend fun setDefaultSystem(system: String) {
        context.dataStore.edit { it[Keys.DEFAULT_SYSTEM] = system }
    }

    suspend fun setDefaultYRule(rule: String) {
        context.dataStore.edit { it[Keys.DEFAULT_Y_RULE] = rule }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setNotificationHour(hour: Int) {
        context.dataStore.edit { it[Keys.NOTIFICATION_HOUR] = hour.toString() }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
