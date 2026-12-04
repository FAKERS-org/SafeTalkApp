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
)