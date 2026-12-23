package com.fakers.safetalkapp.feature.journal

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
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
class JournalMvvmTest {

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
    fun submitJournalPersistsEntryInRepository() = runTest {
        val repo = InMemoryJournalRepository()
        val viewModel = AnonymousSharingViewModel(initialTopic = "Gratitude", repository = repo)

        viewModel.onEmotionSelect(JournalEmotion.HAPPY)
        viewModel.onContentChange("Had a calm tea break.")

        var saved = false
        viewModel.submitJournal { saved = true }
        advanceUntilIdle()

        assertTrue(saved)
        val latest = repo.entries.first().first()
        assertEquals("Gratitude", latest.topic)
        assertEquals(JournalEmotion.HAPPY, latest.emotion)
        assertEquals("Had a calm tea break.", latest.content)
    }
}
