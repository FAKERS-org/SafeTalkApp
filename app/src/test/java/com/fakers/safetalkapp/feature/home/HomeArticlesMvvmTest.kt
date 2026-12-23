package com.fakers.safetalkapp.feature.home

import com.fakers.safetalkapp.core.session.SessionRepository
import com.fakers.safetalkapp.core.session.UserSession
import com.fakers.safetalkapp.feature.notifications.InMemoryNotificationRepository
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
class HomeArticlesMvvmTest {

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
    fun homeViewModelCombinesSessionNotificationsAndArticles() = runTest {
        val sessionRepo = HomeStubSessionRepository(UserSession("1", "tina@example.com", "Tina", 0L))
        val articleRepo = InMemoryArticleRepository()
        val notifRepo = InMemoryNotificationRepository()

        val homeViewModel = HomeViewModel(sessionRepo, articleRepo, notifRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            homeViewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals("Tina", homeViewModel.uiState.value.userName)
        assertEquals(3, homeViewModel.uiState.value.unreadNotificationsCount)
        assertEquals(2, homeViewModel.uiState.value.articles.size)

        notifRepo.markAllAsRead()
        advanceUntilIdle()
        assertEquals(0, homeViewModel.uiState.value.unreadNotificationsCount)
    }

    @Test
    fun togglingLikeAndBookmarkInArticleDetailSyncsToResourceLibrary() = runTest {
        val articleRepo = InMemoryArticleRepository()
        val detailViewModel = ArticleDetailViewModel("1", articleRepo)
        val libraryViewModel = ResourceLibraryViewModel(articleRepo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            detailViewModel.uiState.collect {}
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            libraryViewModel.uiState.collect {}
        }
        advanceUntilIdle()

        detailViewModel.onToggleLike()
        detailViewModel.onToggleBookmark()
        advanceUntilIdle()

        assertEquals(988, detailViewModel.uiState.value.article?.likesCount)
        assertTrue(detailViewModel.uiState.value.article?.isBookmarked == true)
        assertTrue(libraryViewModel.uiState.value.articles.first { it.id == "1" }.isBookmarked)
    }
}

private class HomeStubSessionRepository(initial: UserSession?) : SessionRepository {
    override val session = MutableStateFlow(initial)
    override suspend fun signIn(identifier: String, password: String): UserSession = error("unused")
    override suspend fun signUp(email: String, password: String): UserSession = error("unused")
    override suspend fun signOut() { session.value = null }
    override suspend fun updateDisplayName(displayName: String) {
        session.value = session.value?.copy(displayName = displayName)
    }
}
