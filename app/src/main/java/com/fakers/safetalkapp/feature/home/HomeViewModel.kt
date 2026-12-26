package com.fakers.safetalkapp.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fakers.safetalkapp.core.di.appContainer
import com.fakers.safetalkapp.core.session.SessionRepository
import com.fakers.safetalkapp.feature.notifications.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeViewModel(
    sessionRepository: SessionRepository,
    articleRepository: ArticleRepository,
    notificationRepository: NotificationRepository,
    private val dateProvider: () -> String = ::formatTodayDate,
) : ViewModel() {

    data class UiState(
        val userName: String = "Tina",
        val dateText: String = formatTodayDate(),
        val unreadNotificationsCount: Int = 0,
        val searchQuery: String = "",
        val articles: List<MindfulArticleItem> = emptyList(),
    )

    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<UiState> = combine(
        sessionRepository.session,
        articleRepository.articles,
        notificationRepository.notifications,
        searchQuery,
    ) { session, articles, notifications, query ->
        val filtered = if (query.isBlank()) {
            articles.take(2)
        } else {
            articles.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
            }
        }
        UiState(
            userName = session?.displayName?.ifBlank { "Friend" } ?: "Friend",
            dateText = dateProvider(),
            unreadNotificationsCount = notifications.count { it.isUnread },
            searchQuery = query,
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

    companion object {
        fun formatTodayDate(): String =
            SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date())

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    sessionRepository = appContainer.sessionRepository,
                    articleRepository = appContainer.articleRepository,
                    notificationRepository = appContainer.notificationRepository,
                )
            }
        }
    }
}
