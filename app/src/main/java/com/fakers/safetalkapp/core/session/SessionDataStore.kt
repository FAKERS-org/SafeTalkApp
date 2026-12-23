package com.fakers.safetalkapp.core.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import java.io.File

/** App-wide singleton DataStore for session state. */
val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "safetalk_session")

internal object SessionKeys {
    // Active session keys
    val USER_ID = stringPreferencesKey("session_user_id")
    val EMAIL = stringPreferencesKey("session_email")
    val DISPLAY_NAME = stringPreferencesKey("session_display_name")
    val CREATED_AT = longPreferencesKey("session_created_at")

    // Registered account keys (persisted across logout)
    val ACCOUNT_EMAIL = stringPreferencesKey("account_email")
    val ACCOUNT_SALT = stringPreferencesKey("account_salt")
    val ACCOUNT_PASSWORD_HASH = stringPreferencesKey("account_password_hash")
    val ACCOUNT_DISPLAY_NAME = stringPreferencesKey("account_display_name")
}

/** Helper for constructing an isolated test DataStore instance. */
internal fun testSessionDataStore(scope: CoroutineScope, produceFile: () -> File): DataStore<Preferences> =
    PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = produceFile,
    )
