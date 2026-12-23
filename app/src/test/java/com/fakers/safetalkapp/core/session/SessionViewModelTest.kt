package com.fakers.safetalkapp.core.session

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeRepo = FakeSessionRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialUiStateIsSignedOutWhenRepositoryHasNoSession() = runTest {
        val viewModel = SessionViewModel(fakeRepo)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is SessionViewModel.UiState.SignedOut)
    }

    @Test
    fun signInSuccessUpdatesRepositorySession() = runTest {
        val viewModel = SessionViewModel(fakeRepo)
        advanceUntilIdle()

        viewModel.signIn("user@example.com", "password123")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is SessionViewModel.UiState.SignedIn)
        assertEquals("user@example.com", (state as SessionViewModel.UiState.SignedIn).session.email)
        assertFalse(viewModel.formState.value.isLoading)
        assertNull(viewModel.formState.value.errorMessage)
    }

    @Test
    fun signInErrorUpdatesFormStateWithErrorMessage() = runTest {
        fakeRepo.shouldFailAuth = true
        val viewModel = SessionViewModel(fakeRepo)
        advanceUntilIdle()

        viewModel.signIn("user@example.com", "wrong")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is SessionViewModel.UiState.SignedOut)
        assertFalse(viewModel.formState.value.isLoading)
        assertEquals("Incorrect email or password.", viewModel.formState.value.errorMessage)
    }

    @Test
    fun dismissErrorClearsErrorMessageInFormState() = runTest {
        fakeRepo.shouldFailAuth = true
        val viewModel = SessionViewModel(fakeRepo)
        advanceUntilIdle()

        viewModel.signIn("user@example.com", "wrong")
        advanceUntilIdle()
        assertNotNull(viewModel.formState.value.errorMessage)

        viewModel.dismissError()
        assertNull(viewModel.formState.value.errorMessage)
    }

    @Test
    fun signOutUpdatesUiStateToSignedOut() = runTest {
        val viewModel = SessionViewModel(fakeRepo)
        advanceUntilIdle()

        viewModel.signUp("user@example.com", "password123")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is SessionViewModel.UiState.SignedIn)

        viewModel.signOut()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is SessionViewModel.UiState.SignedOut)
    }
}

private class FakeSessionRepository : SessionRepository {
    override val session = MutableStateFlow<UserSession?>(null)
    var shouldFailAuth = false

    override suspend fun signIn(identifier: String, password: String): UserSession {
        if (shouldFailAuth) throw AuthException.InvalidCredentials()
        val userSession = UserSession("1", identifier, identifier.substringBefore('@'), 0L)
        session.value = userSession
        return userSession
    }

    override suspend fun signUp(email: String, password: String): UserSession {
        if (shouldFailAuth) throw AuthException.InvalidEmail(email)
        val userSession = UserSession("1", email, email.substringBefore('@'), 0L)
        session.value = userSession
        return userSession
    }

    override suspend fun signOut() {
        session.value = null
    }

    override suspend fun updateDisplayName(displayName: String) {
        val current = session.value ?: return
        session.value = current.copy(displayName = displayName)
    }
}
