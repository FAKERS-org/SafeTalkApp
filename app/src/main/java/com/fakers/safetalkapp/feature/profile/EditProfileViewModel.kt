package com.fakers.safetalkapp.feature.profile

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

class EditProfileViewModel(
    private val sessionRepository: SessionRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    data class UiState(
        val nickname: String = "",
        val bio: String = "",
        val isSaving: Boolean = false,
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val session = sessionRepository.session.first()
            val details = profileRepository.profileDetails.first()
            _uiState.update {
                it.copy(
                    nickname = session?.displayName?.takeIf { name -> name.isNotBlank() }
                        ?: details.displayName,
                    bio = details.bio,
                )
            }
        }
    }

    fun onNicknameChange(nickname: String) {
        _uiState.update { it.copy(nickname = nickname) }
    }

    fun onBioChange(bio: String) {
        _uiState.update { it.copy(bio = bio) }
    }

    fun saveProfile(onSaved: () -> Unit) {
        val current = _uiState.value
        if (current.isSaving) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            if (current.nickname.isNotBlank()) {
                sessionRepository.updateDisplayName(current.nickname)
            }
            profileRepository.updateBio(current.bio)
            _uiState.update { it.copy(isSaving = false) }
            onSaved()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                EditProfileViewModel(
                    sessionRepository = appContainer.sessionRepository,
                    profileRepository = appContainer.profileRepository,
                )
            }
        }
    }
}
