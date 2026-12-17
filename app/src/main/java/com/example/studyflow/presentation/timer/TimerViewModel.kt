package com.example.studyflow.presentation.timer

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyflow.R
import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.example.studyflow.notification.TimerNotifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TimerViewModel(
    private val notifier: TimerNotifier,
    private val analytics: AnalyticsTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimerUiState(notificationsAllowed = notifier.hasPermission()))
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun onScreenShown() {
        analytics.logScreenView("focus")
    }

    fun onTaskSelected(title: String) {
        _uiState.update { it.copy(taskTitle = title) }
    }

    fun onClearTask() {
        _uiState.update { it.copy(taskTitle = null) }
    }

    fun onDurationSelected(seconds: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(selectedSeconds = seconds, remainingSeconds = seconds, isFinished = false) }
    }

    fun onStart() {
        if (_uiState.value.isRunning) return
        if (_uiState.value.remainingSeconds == 0) {
            _uiState.update { it.copy(remainingSeconds = it.selectedSeconds) }
        }
        timerJob = viewModelScope.launch {
            _uiState.update { it.copy(isRunning = true, isFinished = false) }
            while (_uiState.value.remainingSeconds > 0) {
                delay(1000)
                _uiState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
            }
            _uiState.update { it.copy(isRunning = false, isFinished = true) }
            onTimeUp()
        }
    }

    fun onPause() {
        timerJob?.cancel()
        _uiState.update { it.copy(isRunning = false) }
    }

    fun onReset() {
        timerJob?.cancel()
        _uiState.update { it.copy(remainingSeconds = it.selectedSeconds, isRunning = false, isFinished = false) }
    }

    fun onPermissionResult(granted: Boolean) {
        _uiState.update {
            it.copy(
                notificationsAllowed = granted,
                errorMessageRes = if (granted) null else R.string.timer_permission_denied
            )
        }
    }

    fun onErrorShown() {
        _uiState.update { it.copy(errorMessageRes = null) }
    }

    private fun onTimeUp() {
        val sent = notifier.showTimeUp()
        if (!sent) {
            Log.w("TimerViewModel", "Notification was not shown: permission missing")
            _uiState.update { it.copy(notificationsAllowed = false, errorMessageRes = R.string.timer_permission_denied) }
        }
    }
}
