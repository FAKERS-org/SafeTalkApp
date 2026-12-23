package com.fakers.safetalkapp.feature.home

import androidx.compose.ui.graphics.vector.ImageVector
import com.fakers.safetalkapp.core.ui.theme.SemanticColorPair

data class DashboardFeatureItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val colorPair: SemanticColorPair,
)

data class MindfulArticleItem(
    val id: String,
    val category: String,
    val title: String,
    val likesCount: String,
    val viewsCount: String,
    val isBookmarked: Boolean = false,
)

data class ArticleSection(
    val heading: String,
    val body: String,
)

data class ArticleDetailModel(
    val id: String,
    val category: String,
    val title: String,
    val fullTitle: String,
    val authorInitials: String,
    val authorName: String,
    val publishedLabel: String,
    val intro: String,
    val sections: List<ArticleSection>,
    val likesCount: Int,
    val viewsLabel: String,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
) {
    fun toSummaryItem(): MindfulArticleItem = MindfulArticleItem(
        id = id,
        category = category,
        title = title,
        likesCount = formatLikes(likesCount),
        viewsCount = viewsLabel,
        isBookmarked = isBookmarked,
    )

    companion object {
        private fun formatLikes(count: Int): String = when {
            count >= 1000 -> String.format("%.1fK LIKES", count / 1000.0).replace(".0K", "K")
            else -> "$count LIKES"
        }
    }
}
