package com.fakers.safetalkapp.feature.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fakers.safetalkapp.core.di.appContainer
import com.fakers.safetalkapp.core.session.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SupportGroupBrowseViewModel(
    private val communityRepository: CommunityPostRepository,
    sessionRepository: SessionRepository,
) : ViewModel() {

    data class UiState(
        val userName: String = "SafeTalk Member",
        val totalPostsCount: Int = 25,
        val selectedCategory: String = "Trending",
        val posts: List<CommunityPostUiModel> = emptyList(),
    )

    private val selectedCategory = MutableStateFlow("Trending")

    val uiState: StateFlow<UiState> = combine(
        sessionRepository.session,
        communityRepository.supportPosts,
        selectedCategory,
    ) { session, posts, category ->
        val supportOnly = posts.filter { it.id.startsWith("support_") || it.id.startsWith("post_") }
        val filtered = if (category == "Trending") {
            supportOnly
        } else {
            supportOnly.filter { post ->
                post.bodyText.contains(category, ignoreCase = true) ||
                    post.hashtags.any { it.contains(category, ignoreCase = true) }
            }.ifEmpty { supportOnly }
        }
        UiState(
            userName = session?.displayName?.ifBlank { "SafeTalk Member" } ?: "SafeTalk Member",
            totalPostsCount = 23 + supportOnly.size,
            selectedCategory = category,
            posts = filtered,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState(),
    )

    fun onCategorySelected(category: String) {
        selectedCategory.value = category
    }

    fun onLikeToggle(postId: String) {
        viewModelScope.launch {
            communityRepository.toggleSupportPostLike(postId)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SupportGroupBrowseViewModel(
                    communityRepository = appContainer.communityRepository,
                    sessionRepository = appContainer.sessionRepository,
                )
            }
        }
    }
}
