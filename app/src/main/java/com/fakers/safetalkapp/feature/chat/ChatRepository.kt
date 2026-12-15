package com.fakers.safetalkapp.feature.chat

/**
 * Local sample data source shared by the chat list and chat detail screens.
 *
 * Both screens previously hard-coded their own copies of the same threads /
 * messages, which left navigation with no way to turn a selected thread ID
 * back into the thread that was tapped. Keeping the sample data here gives
 * the graph one lookup point: route argument -> thread -> detail screen.
 */
object ChatRepository {
    val threads: List<ChatThreadItem> = listOf(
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

    fun findThread(threadId: String): ChatThreadItem? =
        threads.firstOrNull { it.id == threadId }
}
