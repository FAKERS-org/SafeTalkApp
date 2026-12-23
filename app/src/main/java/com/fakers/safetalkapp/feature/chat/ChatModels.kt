package com.fakers.safetalkapp.feature.chat

data class ActiveFriendItem(
    val id: String,
    val name: String,
    val isOnline: Boolean = true,
)

data class ChatThreadItem(
    val id: String,
    val name: String,
    val lastMessage: String,
    val timeLabel: String,
    val unreadCount: Int = 0,
    val isOnline: Boolean = false,
)

data class ChatMessageItem(
    val id: String,
    val text: String,
    val timestamp: String,
    val isFromMe: Boolean,
    val isRead: Boolean = true,
    val hasPhotoAttachment: Boolean = false,
)

data class PeerListenerItem(
    val id: String,
    val name: String,
    val role: String,
    val isOnline: Boolean,
)
