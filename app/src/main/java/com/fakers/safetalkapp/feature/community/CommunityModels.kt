package com.fakers.safetalkapp.feature.community

data class StoryItem(
    val id: String,
    val username: String,
    val isCurrentUser: Boolean = false,
    val hasUnseenStory: Boolean = true,
    val avatarInitial: String = username.take(1).uppercase(),
)

data class CommunityPostItem(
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

data class CommunityPostUiModel(
    val id: String,
    val authorName: String,
    val timeAgo: String,
    val bodyText: String,
    val hashtags: List<String>,
    val hasMediaGallery: Boolean = false,
    val extraPhotoCount: Int = 0,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
)

data class CommunityComment(
    val id: String,
    val authorName: String,
    val body: String,
    val timeAgo: String,
)