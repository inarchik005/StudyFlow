package com.example.studyflow.presentation.profile

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyflow.R
import com.example.studyflow.domain.model.TaskStats
import com.example.studyflow.domain.model.ThemeMode
import com.example.studyflow.domain.repository.AuthRepository
import com.example.studyflow.domain.repository.SettingsRepository
import com.example.studyflow.domain.usecase.ObserveTaskStatsUseCase
import com.example.studyflow.domain.analytics.AnalyticsTracker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val name: String? = null,
    val email: String = "",
    val stats: TaskStats = TaskStats(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isSignedOut: Boolean = false,
    @StringRes val messageRes: Int? = null
)

private data class ProfileEvents(val isSignedOut: Boolean = false, @StringRes val messageRes: Int? = null)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    observeStats: ObserveTaskStatsUseCase,
    private val settingsRepository: SettingsRepository,
    analytics: AnalyticsTracker
) : ViewModel() {

    private val events = MutableStateFlow(ProfileEvents())

    val uiState: StateFlow<ProfileUiState> = combine(
        authRepository.userName,
        observeStats().catch { e ->
            Log.e("ProfileViewModel", "Failed to load stats", e)
            emit(TaskStats())
        },
        settingsRepository.themeMode,
        events
    ) { name, stats, theme, e ->
        ProfileUiState(
            name = name,
            email = authRepository.currentUserEmail.orEmpty(),
            stats = stats,
            themeMode = theme,
            isSignedOut = e.isSignedOut,
            messageRes = e.messageRes
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState(email = authRepository.currentUserEmail.orEmpty()))

    init {
        analytics.logScreenView("profile")
    }

    fun onThemeSelected(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun onNameSave(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            try {
                authRepository.updateName(name)
                events.update { it.copy(messageRes = R.string.message_name_saved) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Failed to save the name", e)
                events.update { it.copy(messageRes = R.string.error_generic) }
            }
        }
    }

    fun onSignOut() {
        authRepository.signOut()
        events.update { it.copy(isSignedOut = true) }
    }

    fun onMessageShown() = events.update { it.copy(messageRes = null) }
}
