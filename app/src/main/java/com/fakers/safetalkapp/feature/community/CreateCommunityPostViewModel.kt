package com.fakers.safetalkapp.feature.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fakers.safetalkapp.core.di.appContainer
import com.fakers.safetalkapp.core.session.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CreateCommunityPostViewModel(
    private val communityRepository: CommunityPostRepository,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    data class UiState(
        val postBody: String = "",
        val selectedAttachment: String? = null,
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val savedDraft = communityRepository.draft.first()
            if (savedDraft.isNotEmpty()) {
                _uiState.update { it.copy(postBody = savedDraft) }
            }
        }
    }

    fun onBodyChange(body: String) {
        _uiState.update { it.copy(postBody = body.take(MAX_POST_CHARS)) }
    }

    fun onAttachmentSelected(attachment: String) {
        _uiState.update { it.copy(selectedAttachment = attachment) }
    }

    fun saveDraft(onSaved: () -> Unit = {}) {
        val body = _uiState.value.postBody
        viewModelScope.launch {
            communityRepository.saveDraft(body)
            onSaved()
        }
    }

    fun publishPost(onPublished: () -> Unit) {
        val body = _uiState.value.postBody.trim()
        if (body.isEmpty()) return
        viewModelScope.launch {
            val author = sessionRepository.session.first()?.displayName ?: "Anonymous"
            communityRepository.createPost(authorName = author, body = body)
            _uiState.update { UiState() }
            onPublished()
        }
    }

    companion object {
        const val MAX_POST_CHARS = 300

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CreateCommunityPostViewModel(
                    communityRepository = appContainer.communityRepository,
                    sessionRepository = appContainer.sessionRepository,
                )
            }
        }
    }
}
