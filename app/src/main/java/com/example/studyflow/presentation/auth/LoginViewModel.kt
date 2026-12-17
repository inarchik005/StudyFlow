package com.example.studyflow.presentation.auth

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyflow.R
import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.example.studyflow.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val isCreateMode: Boolean = false,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSignedIn: Boolean = false,
    @StringRes val nameErrorRes: Int? = null,
    @StringRes val emailErrorRes: Int? = null,
    @StringRes val passwordErrorRes: Int? = null,
    @StringRes val errorRes: Int? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    analytics: AnalyticsTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        analytics.logScreenView("login")
    }

    fun onModeToggle() = _uiState.update {
        it.copy(isCreateMode = !it.isCreateMode, errorRes = null, nameErrorRes = null, passwordErrorRes = null)
    }

    fun onNameChange(name: String) = _uiState.update { it.copy(name = name, nameErrorRes = null, errorRes = null) }

    fun onEmailChange(email: String) = _uiState.update { it.copy(email = email.trim(), emailErrorRes = null, errorRes = null) }

    fun onPasswordChange(password: String) = _uiState.update { it.copy(password = password, passwordErrorRes = null, errorRes = null) }

    fun onSubmit() {
        val state = _uiState.value
        if (!validate(state)) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorRes = null) }
            try {
                if (state.isCreateMode) {
                    authRepository.signUp(state.name, state.email, state.password)
                } else {
                    authRepository.signIn(state.email, state.password)
                }
                _uiState.update { it.copy(isLoading = false, isSignedIn = true, password = "") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorRes = e.toUserMessageRes()) }
            }
        }
    }

    private fun validate(state: LoginUiState): Boolean {
        val nameError = if (state.isCreateMode && state.name.isBlank()) R.string.auth_error_name else null
        val emailError = if (!Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) R.string.auth_error_email else null
        val passwordError = when {
            state.password.isBlank() -> R.string.auth_error_password_empty
            state.isCreateMode && state.password.length < MIN_PASSWORD -> R.string.auth_error_weak_password
            else -> null
        }
        _uiState.update { it.copy(nameErrorRes = nameError, emailErrorRes = emailError, passwordErrorRes = passwordError) }
        return nameError == null && emailError == null && passwordError == null
    }

    private companion object {
        const val MIN_PASSWORD = 6
    }
}
