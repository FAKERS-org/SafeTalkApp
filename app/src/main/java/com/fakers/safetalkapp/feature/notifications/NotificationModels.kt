package com.fakers.safetalkapp.feature.notifications

enum class NotificationFilter(val label: String) {
    ALL("All activity"),
    MENTIONS("Mentions"),
    REQUESTS("Requests"),
}

enum class NotificationSection(val title: String) {
    TODAY("Today"),
    YESTERDAY("Yesterday"),
}

enum class NotificationActionType {
    POST_THUMBNAIL,
    UNREAD_DOT,
    FOLLOW_BUTTON,
    NONE,
}

data class CircleNotificationItem(
    val id: String,
    val actorName: String,
    val message: String,
    val timeAgo: String,
    val section: NotificationSection,
    val category: NotificationFilter,
    val actionType: NotificationActionType,
    val isUnread: Boolean = false,
    val isFollowing: Boolean = false,
)