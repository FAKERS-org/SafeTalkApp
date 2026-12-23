package com.fakers.safetalkapp.feature.chat

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
class ChatMvvmTest {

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
    fun sendingMessageUpdatesMessagesAndThreadPreview() = runTest {
        val repository = InMemoryChatRepository()
        val detailViewModel = ChatDetailViewModel(threadId = "2", repository = repository)
        val listViewModel = ChatListViewModel(repository = repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            detailViewModel.uiState.collect {}
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            listViewModel.uiState.collect {}
        }
        advanceUntilIdle()

        // Opening thread 2 marks it read
        assertEquals(0, repository.observeThread("2").first()?.unreadCount)

        detailViewModel.onDraftChange("Hello ufo67!")
        detailViewModel.sendMessage()
        advanceUntilIdle()

        assertEquals("", detailViewModel.uiState.value.messageDraft)
        assertEquals("Hello ufo67!", detailViewModel.uiState.value.messages.last().text)
        val updatedThread = listViewModel.uiState.value.threads.first { it.id == "2" }
        assertEquals("You: Hello ufo67!", updatedThread.lastMessage)
    }

    @Test
    fun searchQueryFiltersThreadsAndPeerListeners() = runTest {
        val repository = InMemoryChatRepository()
        val listViewModel = ChatListViewModel(repository)
        val newChatViewModel = NewChatViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            listViewModel.uiState.collect {}
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            newChatViewModel.uiState.collect {}
        }
        advanceUntilIdle()

        listViewModel.onSearchQueryChange("zara")
        newChatViewModel.onSearchQueryChange("mindfulness")
        advanceUntilIdle()

        assertEquals(1, listViewModel.uiState.value.threads.size)
        assertEquals("zara", listViewModel.uiState.value.threads.first().name)
        assertEquals(1, newChatViewModel.uiState.value.peerListeners.size)
        assertTrue(newChatViewModel.uiState.value.peerListeners.first().name == "zara")
    }
}
