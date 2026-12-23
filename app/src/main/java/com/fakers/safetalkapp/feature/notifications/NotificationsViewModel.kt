package com.fakers.safetalkapp.feature.notifications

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

class NotificationsViewModel(
    private val repository: NotificationRepository,
) : ViewModel() {

    data class UiState(
        val selectedFilter: NotificationFilter = NotificationFilter.ALL,
        val unreadCount: Int = 0,
        val todayItems: List<CircleNotificationItem> = emptyList(),
        val yesterdayItems: List<CircleNotificationItem> = emptyList(),
    )

    private val selectedFilter = MutableStateFlow(NotificationFilter.ALL)

    val uiState: StateFlow<UiState> = combine(
        selectedFilter,
        repository.notifications,
    ) { filter, notifications ->
        val filtered = when (filter) {
            NotificationFilter.ALL -> notifications
            NotificationFilter.MENTIONS -> notifications.filter { it.category == NotificationFilter.MENTIONS }
            NotificationFilter.REQUESTS -> notifications.filter { it.category == NotificationFilter.REQUESTS }
        }
        UiState(
            selectedFilter = filter,
            unreadCount = notifications.count { it.isUnread },
            todayItems = filtered.filter { it.section == NotificationSection.TODAY },
            yesterdayItems = filtered.filter { it.section == NotificationSection.YESTERDAY },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState(),
    )

    fun onFilterSelected(filter: NotificationFilter) {
        selectedFilter.value = filter
    }

    fun onMarkAllAsRead() {
        viewModelScope.launch {
            repository.markAllAsRead()
        }
    }

    fun onNotificationClick(id: String) {
        viewModelScope.launch {
            repository.markAsRead(id)
        }
    }

    fun onFollowToggle(id: String) {
        viewModelScope.launch {
            repository.toggleFollow(id)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NotificationsViewModel(appContainer.notificationRepository)
            }
        }
    }
}
