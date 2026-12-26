package com.fakers.safetalkapp.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fakers.safetalkapp.core.di.appContainer
import com.fakers.safetalkapp.core.preferences.PreferencesRepository
import com.fakers.safetalkapp.core.session.SessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    sessionRepository: SessionRepository,
) : ViewModel() {

    data class UiState(
        val notificationsEnabled: Boolean = true,
        val darkModeEnabled: Boolean = false,
        val anonymousByDefault: Boolean = true,
        val accountEmail: String = "",
    )

    val uiState: StateFlow<UiState> = combine(
        preferencesRepository.preferences,
        sessionRepository.session,
    ) { prefs, session ->
        UiState(
            notificationsEnabled = prefs.notificationsEnabled,
            darkModeEnabled = prefs.darkModeEnabled,
            anonymousByDefault = prefs.anonymousByDefault,
            accountEmail = session?.email.orEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState(),
    )

    fun onNotificationsToggle(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun onDarkModeToggle(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkModeEnabled(enabled)
        }
    }

    fun onAnonymousByDefaultToggle(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAnonymousByDefault(enabled)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SettingsViewModel(
                    preferencesRepository = appContainer.preferencesRepository,
                    sessionRepository = appContainer.sessionRepository,
                )
            }
        }
    }
}
