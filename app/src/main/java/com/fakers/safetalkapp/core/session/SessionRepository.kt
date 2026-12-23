package com.fakers.safetalkapp.core.session

import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for the signed-in user session.
 */
interface SessionRepository {
    /** Emits the current session, or null when signed out. Completes never. */
    val session: Flow<UserSession?>

    /**
     * Signs in with an email (or username) and password.
     * @throws AuthException on invalid credentials or missing account.
     */
    suspend fun signIn(identifier: String, password: String): UserSession

    /**
     * Registers a local account and signs it in.
     * @throws AuthException on invalid input or if account exists.
     */
    suspend fun signUp(email: String, password: String): UserSession

    /** Clears the active session while retaining registered account credentials. */
    suspend fun signOut()

    /** Updates the display name of the signed-in user. */
    suspend fun updateDisplayName(displayName: String)
}

/** Domain errors surfaced to the UI as human-readable messages. */
sealed class AuthException(message: String) : Exception(message) {
    class InvalidCredentials : AuthException("Incorrect email or password.")
    class NoAccount : AuthException("No account found. Please sign up first.")
    class AccountExists(email: String) : AuthException("An account for $email already exists. Please sign in.")
    class WeakPassword : AuthException("Password must be at least 6 characters.")
    class InvalidEmail(email: String) : AuthException("\"$email\" is not a valid email address.")
}
