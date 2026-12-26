package com.fakers.safetalkapp.feature.community

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Single source of truth for community stories, feed posts, support group posts, and drafts.
 */
interface CommunityPostRepository {
    val stories: Flow<List<StoryItem>>
    val feedPosts: Flow<List<CommunityPostItem>>
    val supportPosts: Flow<List<CommunityPostUiModel>>
    val draft: Flow<String>

    fun observePost(postId: String): Flow<CommunityPostUiModel?>
    fun observeComments(postId: String): Flow<List<CommunityComment>>

    suspend fun toggleFeedPostLike(postId: String)
    suspend fun toggleFeedPostBookmark(postId: String)
    suspend fun toggleSupportPostLike(postId: String)
    suspend fun addComment(postId: String, authorName: String, body: String)
    suspend fun createPost(authorName: String, body: String, moodTag: String = "Just vent")
    suspend fun saveDraft(body: String)
}

class InMemoryCommunityPostRepository : CommunityPostRepository {

    private val _stories = MutableStateFlow(seedStories())
    private val _feedPosts = MutableStateFlow(seedFeedPosts())
    private val _supportPosts = MutableStateFlow(seedSupportPosts())
    private val _commentsByPost = MutableStateFlow(seedComments())
    private val _draft = MutableStateFlow("")

    override val stories: Flow<List<StoryItem>> = _stories.asStateFlow()
    override val feedPosts: Flow<List<CommunityPostItem>> = _feedPosts.asStateFlow()
    override val supportPosts: Flow<List<CommunityPostUiModel>> = _supportPosts.asStateFlow()
    override val draft: Flow<String> = _draft.asStateFlow()

    override fun observePost(postId: String): Flow<CommunityPostUiModel?> =
        combine(_supportPosts, _feedPosts) { support, feed ->
            support.firstOrNull { it.id == postId }
                ?: feed.firstOrNull { it.id == postId }?.toDetailUiModel()
        }

    override fun observeComments(postId: String): Flow<List<CommunityComment>> =
        combine(_commentsByPost, _supportPosts) { map, _ ->
            map[postId].orEmpty()
        }

    override suspend fun toggleFeedPostLike(postId: String) {
        _feedPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) post.copy(isLiked = !post.isLiked) else post
            }
        }
    }

    override suspend fun toggleFeedPostBookmark(postId: String) {
        _feedPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) post.copy(isBookmarked = !post.isBookmarked) else post
            }
        }
    }

    override suspend fun toggleSupportPostLike(postId: String) {
        var matchedSupport = false
        _supportPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) {
                    matchedSupport = true
                    val nowLiked = !post.isLiked
                    post.copy(
                        isLiked = nowLiked,
                        likesCount = (post.likesCount + if (nowLiked) 1 else -1).coerceAtLeast(0),
                    )
                } else {
                    post
                }
            }
        }
        if (!matchedSupport) {
            toggleFeedPostLike(postId)
        }
    }

    override suspend fun addComment(postId: String, authorName: String, body: String) {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return

        val comment = CommunityComment(
            id = "c_${UUID.randomUUID()}",
            authorName = authorName.ifBlank { "Anonymous" },
            body = trimmed,
            timeAgo = "Just now",
        )
        _commentsByPost.update { map ->
            map + (postId to (map[postId].orEmpty() + comment))
        }
        _supportPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) post.copy(commentsCount = post.commentsCount + 1) else post
            }
        }
        _feedPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) {
                    val count = post.commentsCount.toIntOrNull()
                    if (count != null) post.copy(commentsCount = (count + 1).toString()) else post
                } else {
                    post
                }
            }
        }
    }

    override suspend fun createPost(authorName: String, body: String, moodTag: String) {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return

        val id = "post_${UUID.randomUUID()}"
        val newFeedPost = CommunityPostItem(
            id = id,
            authorName = authorName.ifBlank { "Anonymous" },
            moodTag = moodTag,
            timestamp = "Just now",
            caption = trimmed,
            likesCount = "0",
            commentsCount = "0",
            repostsCount = "0",
            sharesCount = "0",
            photoCount = 0,
        )
        val newSupportPost = CommunityPostUiModel(
            id = id,
            authorName = authorName.ifBlank { "Anonymous" },
            timeAgo = "Just now",
            bodyText = trimmed,
            hashtags = listOf("#SafeTalk"),
            likesCount = 0,
            commentsCount = 0,
        )

        _feedPosts.update { listOf(newFeedPost) + it }
        _supportPosts.update { listOf(newSupportPost) + it }
        _draft.value = ""
    }

    override suspend fun saveDraft(body: String) {
        _draft.value = body
    }

    private fun CommunityPostItem.toDetailUiModel(): CommunityPostUiModel = CommunityPostUiModel(
        id = id,
        authorName = authorName,
        timeAgo = timestamp,
        bodyText = caption,
        hashtags = listOf("#${moodTag.lowercase().replace(" ", "")}", "#SafeTalk"),
        hasMediaGallery = photoCount > 1,
        extraPhotoCount = (photoCount - 1).coerceAtLeast(0),
        likesCount = likesCount.filter { it.isDigit() }.toIntOrNull() ?: 0,
        commentsCount = commentsCount.filter { it.isDigit() }.toIntOrNull() ?: 0,
        isLiked = isLiked,
    )

    companion object {
        fun seedStories(): List<StoryItem> = listOf(
            StoryItem(id = "me", username = "My Story", isCurrentUser = true, hasUnseenStory = false, avatarInitial = "E"),
            StoryItem(id = "1", username = "Erika", hasUnseenStory = true),
            StoryItem(id = "2", username = "ufo67", hasUnseenStory = true),
            StoryItem(id = "3", username = "newS", hasUnseenStory = true),
            StoryItem(id = "4", username = "zara", hasUnseenStory = true),
        )

        fun seedFeedPosts(): List<CommunityPostItem> = listOf(
            CommunityPostItem(
                id = "post_1",
                authorName = "Erika",
                moodTag = "Just vent",
                timestamp = "2h ago | Mon, 10 Nov 2026",
                caption = "Sometimes, I wish we have reset button..",
                likesCount = "1.5K",
                commentsCount = "109",
                repostsCount = "178",
                sharesCount = "22",
                photoCount = 4,
            ),
            CommunityPostItem(
                id = "post_2",
                authorName = "ufo67",
                moodTag = "Grateful",
                timestamp = "4h ago | Mon, 10 Nov 2026",
                caption = "Taking a slow walk outside really cleared my head today. Small steps count.",
                likesCount = "842",
                commentsCount = "46",
                repostsCount = "64",
                sharesCount = "11",
                photoCount = 1,
            ),
        )

        fun seedSupportPosts(): List<CommunityPostUiModel> = listOf(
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

        fun seedComments(): Map<String, List<CommunityComment>> = mapOf(
            "support_1" to listOf(
                CommunityComment(
                    id = "c_1",
                    authorName = "Erika",
                    body = "So happy to hear this — grateful for good doctors and brighter days!",
                    timeAgo = "Just now",
                ),
            ),
            "post_1" to listOf(
                CommunityComment(
                    id = "c_2",
                    authorName = "ufo67",
                    body = "Sending you calm energy today. One small step at a time.",
                    timeAgo = "1h ago",
                ),
            ),
        )
    }
}
