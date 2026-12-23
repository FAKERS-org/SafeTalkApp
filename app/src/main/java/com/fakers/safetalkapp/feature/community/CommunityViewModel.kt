package com.fakers.safetalkapp.feature.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fakers.safetalkapp.core.di.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CommunityViewModel(
    private val repository: CommunityPostRepository,
) : ViewModel() {

    data class UiState(
        val dateText: String = "Tue, 10 November 2026",
        val stories: List<StoryItem> = emptyList(),
        val posts: List<CommunityPostItem> = emptyList(),
    )

    val uiState: StateFlow<UiState> = combine(
        repository.stories,
        repository.feedPosts,
    ) { stories, posts ->
        UiState(
            stories = stories,
            posts = posts,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState(),
    )

    fun onLikeToggle(postId: String) {
        viewModelScope.launch {
            repository.toggleFeedPostLike(postId)
        }
    }

    fun onBookmarkToggle(postId: String) {
        viewModelScope.launch {
            repository.toggleFeedPostBookmark(postId)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CommunityViewModel(appContainer.communityRepository)
            }
        }
    }
}
