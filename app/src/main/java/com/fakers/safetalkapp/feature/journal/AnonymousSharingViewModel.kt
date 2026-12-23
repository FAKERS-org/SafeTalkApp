package com.fakers.safetalkapp.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fakers.safetalkapp.core.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AnonymousSharingViewModel(
    initialTopic: String,
    private val repository: JournalRepository,
) : ViewModel() {

    data class UiState(
        val topic: String = "",
        val selectedEmotion: JournalEmotion = JournalEmotion.VERY_SAD,
        val content: String = "",
    )

    private val _uiState = MutableStateFlow(UiState(topic = initialTopic))
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun onTopicChange(topic: String) {
        _uiState.update { it.copy(topic = topic) }
    }

    fun onEmotionSelect(emotion: JournalEmotion) {
        _uiState.update { it.copy(selectedEmotion = emotion) }
    }

    fun onContentChange(content: String) {
        _uiState.update { it.copy(content = content.take(MAX_JOURNAL_CHARS)) }
    }

    fun submitJournal(onSaved: () -> Unit) {
        val current = _uiState.value
        viewModelScope.launch {
            repository.createEntry(
                topic = current.topic,
                emotion = current.selectedEmotion,
                content = current.content,
            )
            onSaved()
        }
    }

    companion object {
        const val MAX_JOURNAL_CHARS = 500

        fun factory(initialTopic: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AnonymousSharingViewModel(
                    initialTopic = initialTopic,
                    repository = appContainer.journalRepository,
                )
            }
        }
    }
}
