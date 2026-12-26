package com.fakers.safetalkapp.feature.journal

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class JournalEntry(
    val id: String,
    val topic: String,
    val emotion: JournalEmotion,
    val content: String,
    val createdAt: Long,
)

/**
 * Single source of truth for anonymous journal entries.
 */
interface JournalRepository {
    val entries: Flow<List<JournalEntry>>
    suspend fun createEntry(topic: String, emotion: JournalEmotion, content: String): JournalEntry
    suspend fun deleteEntry(entryId: String)
}

class InMemoryJournalRepository : JournalRepository {

    private val _entries = MutableStateFlow(seedEntries())
    override val entries: Flow<List<JournalEntry>> = _entries.asStateFlow()

    override suspend fun createEntry(
        topic: String,
        emotion: JournalEmotion,
        content: String,
    ): JournalEntry {
        val entry = JournalEntry(
            id = UUID.randomUUID().toString(),
            topic = topic.trim(),
            emotion = emotion,
            content = content.trim(),
            createdAt = System.currentTimeMillis(),
        )
        _entries.update { listOf(entry) + it }
        return entry
    }

    override suspend fun deleteEntry(entryId: String) {
        _entries.update { list -> list.filterNot { it.id == entryId } }
    }

    companion object {
        fun seedEntries(): List<JournalEntry> = listOf(
            JournalEntry(
                id = "j_1",
                topic = "Morning walk",
                emotion = JournalEmotion.HAPPY,
                content = "Stepped outside for 15 minutes before checking messages and felt much calmer.",
                createdAt = 1_768_694_400_000L,
            ),
        )
    }
}
