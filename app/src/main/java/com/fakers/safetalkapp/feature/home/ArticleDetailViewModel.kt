package com.fakers.safetalkapp.feature.home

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
import kotlinx.coroutines.launch

class ArticleDetailViewModel(
    private val articleId: String,
    private val repository: ArticleRepository,
) : ViewModel() {

    data class UiState(
        val article: ArticleDetailModel? = null,
    )

    val uiState: StateFlow<UiState> = repository.observeArticle(articleId)
        .map { UiState(article = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState(),
        )

    fun onToggleLike() {
        viewModelScope.launch {
            repository.toggleLike(articleId)
        }
    }

    fun onToggleBookmark() {
        viewModelScope.launch {
            repository.toggleBookmark(articleId)
        }
    }

    companion object {
        fun factory(articleId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ArticleDetailViewModel(
                    articleId = articleId,
                    repository = appContainer.articleRepository,
                )
            }
        }
    }
}
