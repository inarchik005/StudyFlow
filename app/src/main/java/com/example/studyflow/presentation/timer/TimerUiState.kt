package com.example.studyflow.presentation.timer

import androidx.annotation.StringRes

data class TimerUiState(
    val durations: List<Int> = listOf(10, 60, 5 * 60, 25 * 60),
    val selectedSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val notificationsAllowed: Boolean = true,
    @StringRes val errorMessageRes: Int? = null
)
