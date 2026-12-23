package com.fakers.safetalkapp.feature.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fakers.safetalkapp.core.di.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CommunityPostDetailViewModel(
    postId: String,
    repository: CommunityPostRepository,
) : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data class Loaded(val post: CommunityPostUiModel) : UiState
        data object NotFound : UiState
    }

    val uiState: StateFlow<UiState> = repository.observePost(postId)
        .map { post -> if (post != null) UiState.Loaded(post) else UiState.NotFound }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    companion object {
        fun factory(postId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CommunityPostDetailViewModel(
                    postId = postId,
                    repository = appContainer.communityRepository,
                )
            }
        }
    }
}
