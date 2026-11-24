package com.example.studyflow.presentation.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyflow.R
import com.example.studyflow.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSignedIn: Boolean = false,
    @StringRes val errorRes: Int? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LoginUiState(isSignedIn = authRepository.currentUserId != null)
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email.trim(), errorRes = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorRes = null) }
    }

    fun onSignIn() {
        authenticate { authRepository.signIn(it.email, it.password) }
    }

    fun onCreateAccount() {
        authenticate { authRepository.signUp(it.email, it.password) }
    }

    fun onSignOut() {
        authRepository.signOut()
        _uiState.value = LoginUiState()
    }

    private fun authenticate(action: suspend (LoginUiState) -> Unit) {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(errorRes = R.string.auth_error_empty) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorRes = null) }
            try {
                action(state)
                _uiState.update { it.copy(isLoading = false, isSignedIn = true, password = "") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorRes = e.toUserMessageRes()) }
            }
        }
    }
}
