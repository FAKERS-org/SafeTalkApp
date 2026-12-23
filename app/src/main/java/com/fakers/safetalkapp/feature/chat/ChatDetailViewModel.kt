package com.fakers.safetalkapp.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fakers.safetalkapp.core.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatDetailViewModel(
    private val threadId: String,
    private val repository: ChatRepository,
) : ViewModel() {

    data class UiState(
        val friendName: String = "Chat",
        val statusText: String = "Offline",
        val messages: List<ChatMessageItem> = emptyList(),
        val messageDraft: String = "",
    )

    private val messageDraft = MutableStateFlow("")

    val uiState: StateFlow<UiState> = combine(
        repository.observeThread(threadId),
        repository.observeMessages(threadId),
        messageDraft,
    ) { thread, messages, draft ->
        UiState(
            friendName = thread?.name ?: "Chat",
            statusText = if (thread?.isOnline == true) "Online now" else "Offline",
            messages = messages,
            messageDraft = draft,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState(),
    )

    init {
        viewModelScope.launch {
            repository.markThreadRead(threadId)
        }
    }

    fun onDraftChange(draft: String) {
        messageDraft.value = draft
    }

    fun sendMessage() {
        val trimmed = messageDraft.value.trim()
        if (trimmed.isEmpty()) return
        messageDraft.value = ""
        viewModelScope.launch {
            repository.sendMessage(threadId, trimmed)
        }
    }

    companion object {
        fun factory(threadId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ChatDetailViewModel(
                    threadId = threadId,
                    repository = appContainer.chatRepository,
                )
            }
        }
    }
}
