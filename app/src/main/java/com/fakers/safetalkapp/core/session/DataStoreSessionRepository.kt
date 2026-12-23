package com.fakers.safetalkapp.core.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.UUID

class DataStoreSessionRepository(
    private val dataStore: DataStore<Preferences>,
    private val hasher: PasswordHasher = PasswordHasher,
) : SessionRepository {

    override val session: Flow<UserSession?> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val userId = prefs[SessionKeys.USER_ID] ?: return@map null
            UserSession(
                userId = userId,
                email = prefs[SessionKeys.EMAIL].orEmpty(),
                displayName = prefs[SessionKeys.DISPLAY_NAME].orEmpty(),
                createdAt = prefs[SessionKeys.CREATED_AT] ?: 0L,
            )
        }

    override suspend fun signIn(identifier: String, password: String): UserSession {
        val id = identifier.trim().lowercase()
        if (id.isEmpty() || password.isEmpty()) throw AuthException.InvalidCredentials()

        val prefs = dataStore.data.first()
        val accountEmail = prefs[SessionKeys.ACCOUNT_EMAIL]?.lowercase()
            ?: throw AuthException.NoAccount()

        val matchesIdentifier = (id == accountEmail) || (id == prefs[SessionKeys.ACCOUNT_DISPLAY_NAME]?.lowercase())
        if (!matchesIdentifier) throw AuthException.InvalidCredentials()

        val salt = prefs[SessionKeys.ACCOUNT_SALT].orEmpty()
        val storedHash = prefs[SessionKeys.ACCOUNT_PASSWORD_HASH].orEmpty()
        if (storedHash != hasher.hash(password, salt)) throw AuthException.InvalidCredentials()

        return writeSession(
            userId = prefs[SessionKeys.USER_ID] ?: UUID.randomUUID().toString(),
            email = accountEmail,
            displayName = prefs[SessionKeys.ACCOUNT_DISPLAY_NAME] ?: accountEmail.substringBefore('@'),
        )
    }

    override suspend fun signUp(email: String, password: String): UserSession {
        val normalizedEmail = email.trim().lowercase()
        if (!EMAIL_REGEX.matches(normalizedEmail)) throw AuthException.InvalidEmail(email)
        if (password.length < MIN_PASSWORD_LENGTH) throw AuthException.WeakPassword()

        val prefs = dataStore.data.first()
        if (prefs[SessionKeys.ACCOUNT_EMAIL] != null) {
            throw AuthException.AccountExists(prefs[SessionKeys.ACCOUNT_EMAIL]!!)
        }

        val salt = UUID.randomUUID().toString()
        val displayName = normalizedEmail.substringBefore('@')
        dataStore.edit { p ->
            p[SessionKeys.ACCOUNT_EMAIL] = normalizedEmail
            p[SessionKeys.ACCOUNT_SALT] = salt
            p[SessionKeys.ACCOUNT_PASSWORD_HASH] = hasher.hash(password, salt)
            p[SessionKeys.ACCOUNT_DISPLAY_NAME] = displayName
        }
        return writeSession(
            userId = UUID.randomUUID().toString(),
            email = normalizedEmail,
            displayName = displayName,
        )
    }

    override suspend fun signOut() {
        dataStore.edit { p ->
            p.remove(SessionKeys.USER_ID)
            p.remove(SessionKeys.EMAIL)
            p.remove(SessionKeys.DISPLAY_NAME)
            p.remove(SessionKeys.CREATED_AT)
        }
    }

    override suspend fun updateDisplayName(displayName: String) {
        if (session.first() == null) return
        val trimmed = displayName.trim()
        if (trimmed.isEmpty()) return
        dataStore.edit { p ->
            p[SessionKeys.DISPLAY_NAME] = trimmed
            p[SessionKeys.ACCOUNT_DISPLAY_NAME] = trimmed
        }
    }

    private suspend fun writeSession(userId: String, email: String, displayName: String): UserSession {
        val createdAt = System.currentTimeMillis()
        dataStore.edit { p ->
            p[SessionKeys.USER_ID] = userId
            p[SessionKeys.EMAIL] = email
            p[SessionKeys.DISPLAY_NAME] = displayName
            p[SessionKeys.CREATED_AT] = createdAt
        }
        return UserSession(
            userId = userId,
            email = email,
            displayName = displayName,
            createdAt = createdAt,
        )
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        const val MIN_PASSWORD_LENGTH = 6
    }
}
