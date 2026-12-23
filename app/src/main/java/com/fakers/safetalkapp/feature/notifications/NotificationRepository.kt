package com.fakers.safetalkapp.feature.notifications

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Single source of truth for circle notifications.
 */
interface NotificationRepository {
    val notifications: Flow<List<CircleNotificationItem>>

    suspend fun markAsRead(id: String)
    suspend fun markAllAsRead()
    suspend fun toggleFollow(id: String)
}

class InMemoryNotificationRepository : NotificationRepository {

    private val _notifications = MutableStateFlow(seedNotifications())
    override val notifications: Flow<List<CircleNotificationItem>> = _notifications.asStateFlow()

    override suspend fun markAsRead(id: String) {
        _notifications.update { list ->
            list.map { item ->
                if (item.id == id && item.isUnread) item.copy(isUnread = false) else item
            }
        }
    }

    override suspend fun markAllAsRead() {
        _notifications.update { list ->
            list.map { item -> if (item.isUnread) item.copy(isUnread = false) else item }
        }
    }

    override suspend fun toggleFollow(id: String) {
        _notifications.update { list ->
            list.map { item ->
                if (item.id == id) {
                    item.copy(isFollowing = !item.isFollowing, isUnread = false)
                } else {
                    item
                }
            }
        }
    }

    companion object {
        fun seedNotifications(): List<CircleNotificationItem> = listOf(
            CircleNotificationItem(
                id = "1",
                actorName = "Erika and 12 others",
                message = "liked your post.",
                timeAgo = "2 min ago",
                section = NotificationSection.TODAY,
                category = NotificationFilter.ALL,
                actionType = NotificationActionType.POST_THUMBNAIL,
                isUnread = true,
            ),
            CircleNotificationItem(
                id = "2",
                actorName = "ufo67",
                message = "commented: \"This is so us!\"",
                timeAgo = "18 min ago",
                section = NotificationSection.TODAY,
                category = NotificationFilter.MENTIONS,
                actionType = NotificationActionType.UNREAD_DOT,
                isUnread = true,
            ),
            CircleNotificationItem(
                id = "3",
                actorName = "newS",
                message = "started following you.",
                timeAgo = "42 min ago",
                section = NotificationSection.TODAY,
                category = NotificationFilter.REQUESTS,
                actionType = NotificationActionType.FOLLOW_BUTTON,
                isUnread = true,
                isFollowing = false,
            ),
            CircleNotificationItem(
                id = "4",
                actorName = "zara",
                message = "mentioned you in a comment.",
                timeAgo = "Yesterday · 4:32 PM",
                section = NotificationSection.YESTERDAY,
                category = NotificationFilter.MENTIONS,
                actionType = NotificationActionType.POST_THUMBNAIL,
                isUnread = false,
            ),
            CircleNotificationItem(
                id = "5",
                actorName = "Erika",
                message = "reacted to your story.",
                timeAgo = "Yesterday · 11:08 AM",
                section = NotificationSection.YESTERDAY,
                category = NotificationFilter.ALL,
                actionType = NotificationActionType.NONE,
                isUnread = false,
            ),
        )
    }
}
