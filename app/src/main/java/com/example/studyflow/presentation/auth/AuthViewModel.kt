package com.example.studyflow.presentation.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.example.studyflow.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val signedInEmail: String? = null,
    @StringRes val errorRes: Int? = null,
    val errorText: String? = null
)

class AuthViewModel(
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(signedInEmail = auth.currentUser?.email)
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email.trim(), errorRes = null, errorText = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorRes = null, errorText = null) }
    }

    fun onSignUp() {
        val state = _uiState.value
        if (!isInputValid(state)) return
        _uiState.update { it.copy(isLoading = true, errorRes = null, errorText = null) }
        auth.createUserWithEmailAndPassword(state.email, state.password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.update {
                        it.copy(isLoading = false, signedInEmail = auth.currentUser?.email, password = "")
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorRes = R.string.auth_error_sign_up,
                            errorText = task.exception?.localizedMessage
                        )
                    }
                }
            }
    }

    fun onSignIn() {
        val state = _uiState.value
        if (!isInputValid(state)) return
        _uiState.update { it.copy(isLoading = true, errorRes = null, errorText = null) }
        auth.signInWithEmailAndPassword(state.email, state.password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.update {
                        it.copy(isLoading = false, signedInEmail = auth.currentUser?.email, password = "")
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorRes = R.string.auth_error_sign_in,
                            errorText = task.exception?.localizedMessage
                        )
                    }
                }
            }
    }

    private fun isInputValid(state: AuthUiState): Boolean {
        if (state.email.isBlank() || state.password.length < 6) {
            _uiState.update { it.copy(errorRes = R.string.auth_error_invalid_input) }
            return false
        }
        return true
    }

    fun onSignOut() {
        auth.signOut()
        _uiState.update { AuthUiState() }
    }
}
