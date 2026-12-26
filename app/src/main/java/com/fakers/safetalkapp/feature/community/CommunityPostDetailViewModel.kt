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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CommunityPostDetailViewModel(
    private val postId: String,
    private val repository: CommunityPostRepository,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data class Loaded(
            val post: CommunityPostUiModel,
            val comments: List<CommunityComment> = emptyList(),
            val commentDraft: String = "",
        ) : UiState
        data object NotFound : UiState
    }

    private val commentDraft = MutableStateFlow("")

    val uiState: StateFlow<UiState> = combine(
        repository.observePost(postId),
        repository.observeComments(postId),
        commentDraft,
    ) { post, comments, draft ->
        if (post != null) {
            UiState.Loaded(post = post, comments = comments, commentDraft = draft)
        } else {
            UiState.NotFound
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Loading,
    )

    fun onCommentDraftChange(value: String) {
        commentDraft.value = value
    }

    fun onLikeToggle() {
        viewModelScope.launch {
            repository.toggleSupportPostLike(postId)
        }
    }

    fun onSendComment() {
        val text = commentDraft.value.trim()
        if (text.isEmpty()) return
        commentDraft.value = ""
        viewModelScope.launch {
            val author = sessionRepository.session.firstOrNull()?.displayName.orEmpty()
            repository.addComment(postId = postId, authorName = author, body = text)
        }
    }

    companion object {
        fun factory(postId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CommunityPostDetailViewModel(
                    postId = postId,
                    repository = appContainer.communityRepository,
                    sessionRepository = appContainer.sessionRepository,
                )
            }
        }
    }
}
