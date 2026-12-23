package com.fakers.safetalkapp.feature.home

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

class ResourceLibraryViewModel(
    private val repository: ArticleRepository,
) : ViewModel() {

    data class UiState(
        val searchQuery: String = "",
        val selectedCategory: String = "All",
        val categories: List<String> = DEFAULT_CATEGORIES,
        val articles: List<MindfulArticleItem> = emptyList(),
    )

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow("All")

    val uiState: StateFlow<UiState> = combine(
        searchQuery,
        selectedCategory,
        repository.articles,
    ) { query, category, articles ->
        val filtered = articles.filter { article ->
            val matchesCategory = category == "All" ||
                article.category.equals(category, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                article.title.contains(query, ignoreCase = true) ||
                article.category.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
        UiState(
            searchQuery = query,
            selectedCategory = category,
            articles = filtered.map { it.toSummaryItem() },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState(),
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        selectedCategory.value = category
    }

    fun onBookmarkToggle(articleId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(articleId)
        }
    }

    companion object {
        val DEFAULT_CATEGORIES = listOf("All", "Mental Health", "Anxiety", "Meditation", "Self-Care", "Sleep")

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ResourceLibraryViewModel(appContainer.articleRepository)
            }
        }
    }
}
