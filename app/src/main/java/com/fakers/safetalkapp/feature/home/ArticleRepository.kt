package com.fakers.safetalkapp.feature.home

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Single source of truth for mindful articles, likes, and bookmarks.
 */
interface ArticleRepository {
    val articles: Flow<List<ArticleDetailModel>>
    fun observeArticle(articleId: String): Flow<ArticleDetailModel?>
    suspend fun toggleLike(articleId: String)
    suspend fun toggleBookmark(articleId: String)
}

class InMemoryArticleRepository : ArticleRepository {

    private val _articles = MutableStateFlow(seedArticles())
    override val articles: Flow<List<ArticleDetailModel>> = _articles.asStateFlow()

    override fun observeArticle(articleId: String): Flow<ArticleDetailModel?> =
        _articles.map { list -> list.firstOrNull { it.id == articleId } }

    override suspend fun toggleLike(articleId: String) {
        _articles.update { list ->
            list.map { article ->
                if (article.id == articleId) {
                    val nowLiked = !article.isLiked
                    article.copy(
                        isLiked = nowLiked,
                        likesCount = article.likesCount + if (nowLiked) 1 else -1,
                    )
                } else {
                    article
                }
            }
        }
    }

    override suspend fun toggleBookmark(articleId: String) {
        _articles.update { list ->
            list.map { article ->
                if (article.id == articleId) {
                    article.copy(isBookmarked = !article.isBookmarked)
                } else {
                    article
                }
            }
        }
    }

    companion object {
        fun seedArticles(): List<ArticleDetailModel> = listOf(
            ArticleDetailModel(
                id = "1",
                category = "MENTAL HEALTH",
                title = "Small Steps to Better Mental Health",
                fullTitle = "Small Steps to Better Mental Health in Everyday Life",
                authorInitials = "ST",
                authorName = "SafeTalk Mindful Team",
                publishedLabel = "Published on Jan 18, 2026 • 5 min read",
                intro = "Taking care of your mental health doesn't always require grand gestures or radical lifestyle overhauls. Small, consistent daily practices can build deep resilience and peace over time.",
                sections = listOf(
                    ArticleSection(
                        heading = "1. Practice Conscious Breathing",
                        body = "When feeling overwhelmed, take three slow, deep breaths. Inhale through your nose for 4 seconds, hold for 4 seconds, and exhale slowly for 6 seconds.",
                    ),
                    ArticleSection(
                        heading = "2. Express Daily Gratitude",
                        body = "Write down one thing you are grateful for each morning. Shifting your focus toward small positive moments rewire your mind for optimism and calmer reflections.",
                    ),
                    ArticleSection(
                        heading = "3. Connect Anonymously & Support Others",
                        body = "Sharing your thoughts without fear of judgment helps release emotional tension. Remember that you are never alone on your healing journey.",
                    ),
                ),
                likesCount = 987,
                viewsLabel = "5K VIEWS",
            ),
            ArticleDetailModel(
                id = "2",
                category = "ANXIETY",
                title = "The Importance of Daily Well-Being",
                fullTitle = "The Importance of Daily Well-Being and Grounding",
                authorInitials = "ST",
                authorName = "SafeTalk Mindful Team",
                publishedLabel = "Published on Jan 15, 2026 • 4 min read",
                intro = "Daily emotional check-ins create space between stressful triggers and how you respond to them.",
                sections = listOf(
                    ArticleSection(
                        heading = "1. Name What You Feel",
                        body = "Labeling an anxious thought gently reduces its intensity and helps your nervous system settle.",
                    ),
                    ArticleSection(
                        heading = "2. Build a 5-Minute Wind-Down",
                        body = "Step away from screens and jot down two things you can let go of until tomorrow.",
                    ),
                ),
                likesCount = 1515,
                viewsLabel = "8.2K VIEWS",
            ),
            ArticleDetailModel(
                id = "3",
                category = "MEDITATION",
                title = "Mindful Breathing Techniques for Stress",
                fullTitle = "Mindful Breathing Techniques for Stress Relief",
                authorInitials = "ST",
                authorName = "SafeTalk Mindful Team",
                publishedLabel = "Published on Jan 12, 2026 • 6 min read",
                intro = "Simple breath rhythms signal safety to your body and bring attention back to the present moment.",
                sections = listOf(
                    ArticleSection(
                        heading = "1. Box Breathing (4-4-4-4)",
                        body = "Inhale for 4 counts, hold for 4, exhale for 4, and pause for 4. Repeat four cycles.",
                    ),
                    ArticleSection(
                        heading = "2. Extended Exhale",
                        body = "Make your exhale slightly longer than your inhale to activate a calmer heart rate.",
                    ),
                ),
                likesCount = 2100,
                viewsLabel = "12K VIEWS",
            ),
            ArticleDetailModel(
                id = "4",
                category = "SELF-CARE",
                title = "Overcoming Burnout: A Practical Guide",
                fullTitle = "Overcoming Burnout: A Practical Guide to Recovery",
                authorInitials = "ST",
                authorName = "SafeTalk Mindful Team",
                publishedLabel = "Published on Jan 09, 2026 • 7 min read",
                intro = "Burnout builds gradually when energy output consistently exceeds rest and recovery.",
                sections = listOf(
                    ArticleSection(
                        heading = "1. Protect One Rest Block Daily",
                        body = "Schedule even 15 minutes of guilt-free rest where no productivity is expected.",
                    ),
                    ArticleSection(
                        heading = "2. Lean on Peer Support",
                        body = "Talking honestly with someone who listens without judgment eases emotional isolation.",
                    ),
                ),
                likesCount = 3400,
                viewsLabel = "19K VIEWS",
            ),
        )
    }
}
