package com.fakers.safetalkapp.feature.community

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
class CommunityMvvmTest {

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
    fun createPostUpdatesFeedAndCanBeResolvedInDetailViewModel() = runTest {
        val communityRepo = InMemoryCommunityPostRepository()
        val sessionRepo = StubSessionRepository(UserSession("1", "tina@example.com", "Tina", 0L))

        val feedViewModel = CommunityViewModel(communityRepo)
        val createViewModel = CreateCommunityPostViewModel(communityRepo, sessionRepo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            feedViewModel.uiState.collect {}
        }
        advanceUntilIdle()

        var published = false
        createViewModel.onBodyChange("Feeling grateful today!")
        createViewModel.publishPost { published = true }
        advanceUntilIdle()

        assertTrue(published)
        val created = feedViewModel.uiState.value.posts.first()
        assertEquals("Tina", created.authorName)
        assertEquals("Feeling grateful today!", created.caption)

        val detailViewModel = CommunityPostDetailViewModel(created.id, communityRepo, sessionRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            detailViewModel.uiState.collect {}
        }
        advanceUntilIdle()

        val detailState = detailViewModel.uiState.value
        assertTrue(detailState is CommunityPostDetailViewModel.UiState.Loaded)
        assertEquals("Feeling grateful today!", (detailState as CommunityPostDetailViewModel.UiState.Loaded).post.bodyText)

        detailViewModel.onLikeToggle()
        detailViewModel.onCommentDraftChange("So glad to hear that!")
        detailViewModel.onSendComment()
        advanceUntilIdle()

        val updatedState = detailViewModel.uiState.value as CommunityPostDetailViewModel.UiState.Loaded
        assertTrue(updatedState.post.isLiked)
        assertEquals(1, updatedState.post.likesCount)
        assertEquals(1, updatedState.comments.size)
        assertEquals("Tina", updatedState.comments.first().authorName)
        assertEquals("So glad to hear that!", updatedState.comments.first().body)
        assertEquals("", updatedState.commentDraft)
    }

    @Test
    fun toggleLikeAndBookmarkUpdatesRepositoryState() = runTest {
        val communityRepo = InMemoryCommunityPostRepository()
        val feedViewModel = CommunityViewModel(communityRepo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            feedViewModel.uiState.collect {}
        }
        advanceUntilIdle()

        feedViewModel.onLikeToggle("post_1")
        feedViewModel.onBookmarkToggle("post_1")
        advanceUntilIdle()

        val post = feedViewModel.uiState.value.posts.first { it.id == "post_1" }
        assertTrue(post.isLiked)
        assertTrue(post.isBookmarked)
    }
}

private class StubSessionRepository(initial: UserSession?) : SessionRepository {
    override val session = MutableStateFlow(initial)
    override suspend fun signIn(identifier: String, password: String): UserSession = error("unused")
    override suspend fun signUp(email: String, password: String): UserSession = error("unused")
    override suspend fun signOut() { session.value = null }
    override suspend fun updateDisplayName(displayName: String) {
        session.value = session.value?.copy(displayName = displayName)
    }
}
