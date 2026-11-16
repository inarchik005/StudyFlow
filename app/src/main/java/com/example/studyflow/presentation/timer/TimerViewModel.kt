package com.example.studyflow.presentation.timer

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyflow.notification.TimerNotifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TimerViewModel(application: Application) : AndroidViewModel(application) {

    private val notifier = TimerNotifier(application)

    private val _uiState = MutableStateFlow(
        TimerUiState(notificationsAllowed = notifier.hasPermission())
    )
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun onDurationSelected(seconds: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update {
            it.copy(selectedSeconds = seconds, remainingSeconds = seconds, isFinished = false)
        }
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
        _uiState.update {
            it.copy(remainingSeconds = it.selectedSeconds, isRunning = false, isFinished = false)
        }
    }

    fun onPermissionResult(granted: Boolean) {
        _uiState.update {
            it.copy(
                notificationsAllowed = granted,
                errorMessage = if (granted) null else PERMISSION_DENIED_MESSAGE
            )
        }
    }

    fun onErrorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun onTimeUp() {
        val sent = notifier.showTimeUp()
        if (!sent) {
            Log.w("TimerViewModel", "Notification was not shown: permission missing")
            _uiState.update {
                it.copy(notificationsAllowed = false, errorMessage = PERMISSION_DENIED_MESSAGE)
            }
        }
    }

    companion object {
        const val PERMISSION_DENIED_MESSAGE =
            "Notifications are off, so you won't get an alert when time is up. You can turn them on in Settings."
    }
}
