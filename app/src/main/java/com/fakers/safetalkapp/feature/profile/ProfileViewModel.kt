package com.fakers.safetalkapp.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fakers.safetalkapp.core.di.appContainer
import com.fakers.safetalkapp.core.session.SessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ProfileViewModel(
    sessionRepository: SessionRepository,
    profileRepository: ProfileRepository,
) : ViewModel() {

    data class UiState(
        val profile: UserProfileUiState = UserProfileUiState(),
        val savedCollections: List<SavedMomentCollection> = emptyList(),
    )

    val uiState: StateFlow<UiState> = combine(
        sessionRepository.session,
        profileRepository.profileDetails,
        profileRepository.savedCollections,
    ) { session, details, collections ->
        val displayName = session?.displayName?.takeIf { it.isNotBlank() } ?: details.displayName
        val handle = session?.email
            ?.substringBefore('@')
            ?.takeIf { it.isNotBlank() }
            ?.let { "@$it" }
            ?: details.handle
        UiState(
            profile = details.copy(
                displayName = displayName,
                handle = handle,
            ),
            savedCollections = collections,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState(),
    )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ProfileViewModel(
                    sessionRepository = appContainer.sessionRepository,
                    profileRepository = appContainer.profileRepository,
                )
            }
        }
    }
}
