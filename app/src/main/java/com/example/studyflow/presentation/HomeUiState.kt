package com.example.studyflow.presentation

import androidx.annotation.StringRes
import com.example.studyflow.domain.model.StudyTask

const val ALL_CATEGORY = "All"

sealed interface TasksState {
    data object Loading : TasksState
    data class Success(val tasks: List<StudyTask>) : TasksState
    data class Error(@StringRes val messageRes: Int) : TasksState
}

data class HomeUiState(
    val tasksState: TasksState = TasksState.Loading,
    val visibleTasks: List<StudyTask> = emptyList(),
    val categories: List<String> = listOf(ALL_CATEGORY, "Math", "Programming", "Android", "University", "AI", "Languages", "Cybersecurity"),
    val searchQuery: String = "",
    val selectedCategory: String = ALL_CATEGORY,
    val favoriteTaskIds: Set<String> = emptySet(),
    val isImporting: Boolean = false,
    @StringRes val messageRes: Int? = null
)
