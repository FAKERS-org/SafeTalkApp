package com.fakers.safetalkapp.feature.profile

import com.fakers.safetalkapp.core.session.SessionRepository
import com.fakers.safetalkapp.core.session.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileMvvmTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun editProfileUpdatesBothSessionDisplayNameAndProfileBio() = runTest {
        val sessionRepo = ProfileStubSessionRepository(UserSession("1", "enie@safetalk.app", "enie", 0L))
        val profileRepo = InMemoryProfileRepository()

        val profileViewModel = ProfileViewModel(sessionRepo, profileRepo)
        val editViewModel = EditProfileViewModel(sessionRepo, profileRepo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            profileViewModel.uiState.collect {}
        }
        advanceUntilIdle()

        var saved = false
        editViewModel.onNicknameChange("Erika")
        editViewModel.onBioChange("Mindful every morning.")
        editViewModel.saveProfile { saved = true }
        advanceUntilIdle()

        assertTrue(saved)
        assertEquals("Erika", profileViewModel.uiState.value.profile.displayName)
        assertEquals("Mindful every morning.", profileViewModel.uiState.value.profile.bio)
    }
}

private class ProfileStubSessionRepository(initial: UserSession?) : SessionRepository {
    override val session = MutableStateFlow(initial)
    override suspend fun signIn(identifier: String, password: String): UserSession = error("unused")
    override suspend fun signUp(email: String, password: String): UserSession = error("unused")
    override suspend fun signOut() { session.value = null }
    override suspend fun updateDisplayName(displayName: String) {
        session.value = session.value?.copy(displayName = displayName)
    }
}
