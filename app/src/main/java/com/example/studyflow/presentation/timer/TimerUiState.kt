package com.example.studyflow.presentation.timer

import androidx.annotation.StringRes

data class TimerUiState(
    val durations: List<Int> = listOf(10, 5 * 60, 25 * 60, 50 * 60),
    val selectedSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val taskTitle: String? = null,
    val notificationsAllowed: Boolean = true,
    @StringRes val errorMessageRes: Int? = null
) {
    val progress: Float
        get() = if (selectedSeconds == 0) 0f else remainingSeconds.toFloat() / selectedSeconds
}
