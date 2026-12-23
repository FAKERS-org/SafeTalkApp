package com.fakers.safetalkapp.core.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fakers.safetalkapp.core.di.appContainer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SessionViewModel(private val repository: SessionRepository) : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data object SignedOut : UiState
        data class SignedIn(val session: UserSession) : UiState
    }

    data class AuthFormState(
        val isLoading: Boolean = false,
        val errorMessage: String? = null,
    )

    val uiState: StateFlow<UiState> = repository.session
        .map { session -> session?.let { UiState.SignedIn(it) } ?: UiState.SignedOut }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Loading)

    private val _formState = MutableStateFlow(AuthFormState())
    val formState: StateFlow<AuthFormState> = _formState.asStateFlow()

    fun signIn(identifier: String, password: String) = launchAuth {
        repository.signIn(identifier, password)
    }

    fun signUp(email: String, password: String) = launchAuth {
        repository.signUp(email, password)
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
        }
    }

    fun dismissError() {
        _formState.update { it.copy(errorMessage = null) }
    }

    private fun launchAuth(action: suspend () -> UserSession) {
        if (_formState.value.isLoading) return
        _formState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                action()
                _formState.update { it.copy(isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AuthException) {
                _formState.update { it.copy(isLoading = false, errorMessage = e.message) }
            } catch (e: Exception) {
                _formState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Something went wrong. Please try again.",
                    )
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SessionViewModel(appContainer.sessionRepository)
            }
        }
    }
}
