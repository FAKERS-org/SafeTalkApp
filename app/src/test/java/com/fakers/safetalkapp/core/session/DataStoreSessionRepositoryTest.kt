package com.fakers.safetalkapp.core.session

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreSessionRepositoryTest {

    @get:Rule
    val tmpFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private fun createRepository(): DataStoreSessionRepository {
        val file = tmpFolder.newFile("test_session_${System.nanoTime()}.preferences_pb")
        val dataStore = testSessionDataStore(testScope) { file }
        return DataStoreSessionRepository(dataStore)
    }

    @Test
    fun initialSessionIsNull() = testScope.runTest {
        val repo = createRepository()
        assertNull(repo.session.first())
    }

    @Test
    fun signUpWithValidCredentialsSucceedsAndEmitsSession() = testScope.runTest {
        val repo = createRepository()
        val session = repo.signUp("user@example.com", "password123")

        assertEquals("user@example.com", session.email)
        assertEquals("user", session.displayName)
        assertNotNull(session.userId)

        val currentSession = repo.session.first()
        assertNotNull(currentSession)
        assertEquals("user@example.com", currentSession?.email)
    }

    @Test
    fun signUpWithInvalidEmailThrowsInvalidEmail() = testScope.runTest {
        val repo = createRepository()
        var thrown = false
        try {
            repo.signUp("invalid-email", "password123")
        } catch (e: AuthException.InvalidEmail) {
            thrown = true
        }
        assertTrue(thrown)
    }

    @Test
    fun signUpWithShortPasswordThrowsWeakPassword() = testScope.runTest {
        val repo = createRepository()
        var thrown = false
        try {
            repo.signUp("user@example.com", "12345")
        } catch (e: AuthException.WeakPassword) {
            thrown = true
        }
        assertTrue(thrown)
    }

    @Test
    fun signUpTwiceThrowsAccountExists() = testScope.runTest {
        val repo = createRepository()
        repo.signUp("user@example.com", "password123")
        var thrown = false
        try {
            repo.signUp("other@example.com", "password123")
        } catch (e: AuthException.AccountExists) {
            thrown = true
        }
        assertTrue(thrown)
    }

    @Test
    fun signOutClearsSessionButAllowsReLogin() = testScope.runTest {
        val repo = createRepository()
        repo.signUp("user@example.com", "password123")

        repo.signOut()
        assertNull(repo.session.first())

        val reLoggedIn = repo.signIn("user@example.com", "password123")
        assertEquals("user@example.com", reLoggedIn.email)
        assertNotNull(repo.session.first())
    }

    @Test
    fun signInWithWrongPasswordThrowsInvalidCredentials() = testScope.runTest {
        val repo = createRepository()
        repo.signUp("user@example.com", "password123")
        repo.signOut()

        var thrown = false
        try {
            repo.signIn("user@example.com", "wrongpass")
        } catch (e: AuthException.InvalidCredentials) {
            thrown = true
        }
        assertTrue(thrown)
    }

    @Test
    fun signInWithUsernameLocalPartSucceeds() = testScope.runTest {
        val repo = createRepository()
        repo.signUp("john.doe@example.com", "password123")
        repo.signOut()

        val loggedIn = repo.signIn("john.doe", "password123")
        assertEquals("john.doe@example.com", loggedIn.email)
    }

    @Test
    fun updateDisplayNameUpdatesActiveSession() = testScope.runTest {
        val repo = createRepository()
        repo.signUp("user@example.com", "password123")

        repo.updateDisplayName("Jane Doe")
        val session = repo.session.first()
        assertEquals("Jane Doe", session?.displayName)
    }
}
