package com.fakers.safetalkapp.core.preferences

import com.fakers.safetalkapp.core.session.SessionRepository
import com.fakers.safetalkapp.core.session.UserSession
import com.fakers.safetalkapp.feature.profile.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import kotlin.time.Duration.Companion.seconds
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class PreferencesAndSettingsTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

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
    fun settingsViewModelPersistsTogglesThroughDataStore() = runTest(testDispatcher) {
        val dataStore = testPreferencesDataStore(backgroundScope) {
            File(tempFolder.root, "test_prefs.preferences_pb")
        }
        val prefsRepo = DataStorePreferencesRepository(dataStore)
        val sessionRepo = SettingsStubSessionRepository(
            UserSession("1", "tina@safetalk.app", "Tina", 0L),
        )
        val viewModel = SettingsViewModel(prefsRepo, sessionRepo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val initial = withTimeout(5.seconds) {
            viewModel.uiState.first { it.accountEmail == "tina@safetalk.app" }
        }
        assertTrue(initial.notificationsEnabled)
        assertFalse(initial.darkModeEnabled)
        assertTrue(initial.anonymousByDefault)

        viewModel.onNotificationsToggle(false)
        viewModel.onDarkModeToggle(true)
        viewModel.onAnonymousByDefaultToggle(false)
        advanceUntilIdle()

        val updated = withTimeout(5.seconds) {
            viewModel.uiState.first {
                !it.notificationsEnabled && it.darkModeEnabled && !it.anonymousByDefault
            }
        }
        assertFalse(updated.notificationsEnabled)
        assertTrue(updated.darkModeEnabled)
        assertFalse(updated.anonymousByDefault)
    }
}

private class SettingsStubSessionRepository(initial: UserSession?) : SessionRepository {
    override val session = MutableStateFlow(initial)
    override suspend fun signIn(identifier: String, password: String): UserSession = error("unused")
    override suspend fun signUp(email: String, password: String): UserSession = error("unused")
    override suspend fun signOut() { session.value = null }
    override suspend fun updateDisplayName(displayName: String) {
        session.value = session.value?.copy(displayName = displayName)
    }
}
