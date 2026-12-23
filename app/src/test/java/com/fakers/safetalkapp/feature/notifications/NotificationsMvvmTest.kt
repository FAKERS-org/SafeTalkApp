package com.fakers.safetalkapp.feature.notifications

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class NotificationsMvvmTest {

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
    fun filteringAndMarkingReadUpdatesUiState() = runTest {
        val repo = InMemoryNotificationRepository()
        val viewModel = NotificationsViewModel(repo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.unreadCount)

        viewModel.onFilterSelected(NotificationFilter.REQUESTS)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.todayItems.size)
        assertEquals(0, viewModel.uiState.value.yesterdayItems.size)

        viewModel.onFollowToggle("3")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.todayItems.first().isFollowing)
        assertEquals(2, viewModel.uiState.value.unreadCount)

        viewModel.onMarkAllAsRead()
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.unreadCount)
    }
}
