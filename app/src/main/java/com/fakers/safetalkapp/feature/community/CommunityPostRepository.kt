package com.fakers.safetalkapp.feature.community

object CommunityPostRepository {
    val posts: List<CommunityPostUiModel> = listOf(
        CommunityPostUiModel(
            id = "support_1",
            authorName = "User",
            timeAgo = "1m ago",
            bodyText = "Everyday I thank god that I'm alive. Super Duper grateful for Doc F.",
            hashtags = listOf("#gratefulness", "#SafeTalkrocks"),
            hasMediaGallery = true,
            extraPhotoCount = 4,
            likesCount = 45,
            commentsCount = 5,
        ),
        CommunityPostUiModel(
            id = "support_2",
            authorName = "Swifty Taylor",
            timeAgo = "3m ago",
            bodyText = "I feel ABSOLUTELY HUMBLED because of Dr Dalin. She is an amazing doctor, better than Dr. Lorng!",
            hashtags = listOf("#lorngsux", "#gratefulness", "#SafeTalkrocks"),
            likesCount = 31,
            commentsCount = 8,
        ),
        CommunityPostUiModel(
            id = "community_2",
            authorName = "Swifty Taylor",
            timeAgo = "42m ago",
            bodyText = "I feel ABSOLUTELY HUMBLED because of Dr Freud. He is an amazing doctor, better than Dr. Lector!",
            hashtags = listOf("#lectorsux", "#gratefulness"),
            likesCount = 19,
            commentsCount = 3,
        ),
    )

    fun findPost(postId: String): CommunityPostUiModel? =
        posts.firstOrNull { it.id == postId }
}
