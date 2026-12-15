package com.fakers.safetalkapp.feature.community

data class StoryItem(
    val id: String,
    val username: String,
    val isCurrentUser: Boolean = false,
    val hasUnseenStory: Boolean = true,
    val avatarInitial: String = username.take(1).uppercase(),
)

data class FeedPostItem(
    val id: String,
    val authorName: String,
    val moodTag: String,
    val timestamp: String,
    val caption: String,
    val likesCount: String,
    val commentsCount: String,
    val repostsCount: String,
    val sharesCount: String,
    val photoCount: Int = 1,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
)