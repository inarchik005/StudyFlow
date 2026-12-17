package com.example.studyflow.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyflow.domain.model.ThemeMode
import com.example.studyflow.domain.repository.AuthRepository
import com.example.studyflow.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AppViewModel(
    authRepository: AuthRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val isSignedIn: Boolean = authRepository.currentUserId != null

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)
}
