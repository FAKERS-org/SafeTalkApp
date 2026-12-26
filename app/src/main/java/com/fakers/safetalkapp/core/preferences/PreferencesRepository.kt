package com.fakers.safetalkapp.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

val Context.appPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "safetalk_preferences")

data class AppPreferences(
    val notificationsEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val anonymousByDefault: Boolean = true,
)

interface PreferencesRepository {
    val preferences: Flow<AppPreferences>
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setDarkModeEnabled(enabled: Boolean)
    suspend fun setAnonymousByDefault(enabled: Boolean)
}

class DataStorePreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {

    override val preferences: Flow<AppPreferences> = dataStore.data.map { prefs ->
        AppPreferences(
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            darkModeEnabled = prefs[Keys.DARK_MODE_ENABLED] ?: false,
            anonymousByDefault = prefs[Keys.ANONYMOUS_BY_DEFAULT] ?: true,
        )
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    override suspend fun setDarkModeEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.DARK_MODE_ENABLED] = enabled }
    }

    override suspend fun setAnonymousByDefault(enabled: Boolean) {
        dataStore.edit { it[Keys.ANONYMOUS_BY_DEFAULT] = enabled }
    }

    private object Keys {
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val ANONYMOUS_BY_DEFAULT = booleanPreferencesKey("anonymous_by_default")
    }
}

internal fun testPreferencesDataStore(scope: CoroutineScope, produceFile: () -> File): DataStore<Preferences> =
    PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = produceFile,
    )
