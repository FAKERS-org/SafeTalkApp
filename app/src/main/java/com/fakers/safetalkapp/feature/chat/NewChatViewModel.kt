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

class NewChatViewModel(
    repository: ChatRepository,
) : ViewModel() {

    data class UiState(
        val searchQuery: String = "",
        val peerListeners: List<PeerListenerItem> = emptyList(),
    )

    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<UiState> = combine(
        searchQuery,
        repository.peerListeners,
    ) { query, listeners ->
        val filtered = if (query.isBlank()) {
            listeners
        } else {
            listeners.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.role.contains(query, ignoreCase = true)
            }
        }
        UiState(
            searchQuery = query,
            peerListeners = filtered,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState(),
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NewChatViewModel(appContainer.chatRepository)
            }
        }
    }
}
