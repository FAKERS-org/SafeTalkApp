package com.fakers.safetalkapp.feature.chat

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Single source of truth for chat threads, peer listeners, and messages.
 */
interface ChatRepository {
    val threads: Flow<List<ChatThreadItem>>
    val activeFriends: Flow<List<ActiveFriendItem>>
    val peerListeners: Flow<List<PeerListenerItem>>

    fun observeThread(threadId: String): Flow<ChatThreadItem?>
    fun observeMessages(threadId: String): Flow<List<ChatMessageItem>>

    suspend fun sendMessage(threadId: String, text: String)
    suspend fun markThreadRead(threadId: String)
}

/**
 * In-memory implementation seeded with local mock data.
 * Mutations immediately propagate to all observers across screens.
 */
class InMemoryChatRepository : ChatRepository {

    private val _threads = MutableStateFlow(seedThreads())
    private val _activeFriends = MutableStateFlow(seedActiveFriends())
    private val _peerListeners = MutableStateFlow(seedPeerListeners())
    private val _messagesByThread = MutableStateFlow(seedMessagesByThread())

    override val threads: Flow<List<ChatThreadItem>> = _threads.asStateFlow()
    override val activeFriends: Flow<List<ActiveFriendItem>> = _activeFriends.asStateFlow()
    override val peerListeners: Flow<List<PeerListenerItem>> = _peerListeners.asStateFlow()

    override fun observeThread(threadId: String): Flow<ChatThreadItem?> =
        _threads.map { list -> list.firstOrNull { it.id == threadId } }

    override fun observeMessages(threadId: String): Flow<List<ChatMessageItem>> =
        _messagesByThread.map { map -> map[threadId].orEmpty() }

    override suspend fun sendMessage(threadId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        val message = ChatMessageItem(
            id = UUID.randomUUID().toString(),
            text = trimmed,
            timestamp = "Now",
            isFromMe = true,
            isRead = false,
        )

        _messagesByThread.update { map ->
            map + (threadId to (map[threadId].orEmpty() + message))
        }

        _threads.update { list ->
            val updated = list.map { thread ->
                if (thread.id == threadId) {
                    thread.copy(
                        lastMessage = "You: $trimmed",
                        timeLabel = "Now",
                        unreadCount = 0,
                    )
                } else {
                    thread
                }
            }
            updated
        }
    }

    override suspend fun markThreadRead(threadId: String) {
        _threads.update { list ->
            list.map { thread ->
                if (thread.id == threadId && thread.unreadCount > 0) {
                    thread.copy(unreadCount = 0)
                } else {
                    thread
                }
            }
        }
    }

    companion object {
        fun seedThreads(): List<ChatThreadItem> = listOf(
            ChatThreadItem(
                id = "1",
                name = "Erika",
                lastMessage = "You: That face! 💚",
                timeLabel = "9:35",
                unreadCount = 0,
                isOnline = true,
            ),
            ChatThreadItem(
                id = "2",
                name = "ufo67",
                lastMessage = "Did you see the post I sent?",
                timeLabel = "12m",
                unreadCount = 1,
                isOnline = true,
            ),
            ChatThreadItem(
                id = "3",
                name = "newS",
                lastMessage = "That made my whole day.",
                timeLabel = "1h",
                unreadCount = 0,
                isOnline = true,
            ),
            ChatThreadItem(
                id = "4",
                name = "zara",
                lastMessage = "You: Definitely joining next time!",
                timeLabel = "2h",
                unreadCount = 0,
                isOnline = false,
            ),
            ChatThreadItem(
                id = "5",
                name = "Cat people",
                lastMessage = "Erika: This is our kind of chaos.",
                timeLabel = "Yesterday",
                unreadCount = 0,
                isOnline = false,
            ),
        )

        fun seedActiveFriends(): List<ActiveFriendItem> = listOf(
            ActiveFriendItem(id = "1", name = "Erika", isOnline = true),
            ActiveFriendItem(id = "2", name = "ufo67", isOnline = true),
            ActiveFriendItem(id = "3", name = "newS", isOnline = true),
            ActiveFriendItem(id = "4", name = "zara", isOnline = true),
            ActiveFriendItem(id = "5", name = "You", isOnline = false),
        )

        fun seedPeerListeners(): List<PeerListenerItem> = listOf(
            PeerListenerItem(id = "1", name = "Erika", role = "Active Listener", isOnline = true),
            PeerListenerItem(id = "2", name = "ufo67", role = "Support Group Buddy", isOnline = true),
            PeerListenerItem(id = "3", name = "newS", role = "Peer Mentor", isOnline = false),
            PeerListenerItem(id = "4", name = "zara", role = "Mindfulness Guide", isOnline = true),
        )

        fun seedMessagesByThread(): Map<String, List<ChatMessageItem>> = mapOf(
            "1" to listOf(
                ChatMessageItem(
                    id = "m1",
                    text = "Hey! How's your little troublemaker doing?",
                    timestamp = "9:32",
                    isFromMe = false,
                ),
                ChatMessageItem(
                    id = "m2",
                    text = "Currently taking his fifth nap. A very busy morning. 😴",
                    timestamp = "9:33",
                    isFromMe = true,
                    isRead = true,
                ),
                ChatMessageItem(
                    id = "m3",
                    text = "Same energy over here 😂",
                    timestamp = "9:34",
                    isFromMe = false,
                    hasPhotoAttachment = true,
                ),
                ChatMessageItem(
                    id = "m4",
                    text = "That face! Sending this to the cat club immediately. 💚",
                    timestamp = "9:35",
                    isFromMe = true,
                    isRead = true,
                ),
            ),
            "2" to listOf(
                ChatMessageItem(
                    id = "m2_1",
                    text = "Did you see the post I sent?",
                    timestamp = "12m ago",
                    isFromMe = false,
                ),
            ),
            "3" to listOf(
                ChatMessageItem(
                    id = "m3_1",
                    text = "That made my whole day.",
                    timestamp = "1h ago",
                    isFromMe = false,
                ),
            ),
            "4" to listOf(
                ChatMessageItem(
                    id = "m4_1",
                    text = "Definitely joining next time!",
                    timestamp = "2h ago",
                    isFromMe = true,
                    isRead = true,
                ),
            ),
            "5" to listOf(
                ChatMessageItem(
                    id = "m5_1",
                    text = "Erika: This is our kind of chaos.",
                    timestamp = "Yesterday",
                    isFromMe = false,
                ),
            ),
        )
    }
}
