package com.example.studyflow.presentation.tasks

import androidx.annotation.StringRes
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.domain.model.TaskStats

enum class SectionType { OVERDUE, TODAY, UPCOMING, DONE }

data class TaskSection(val type: SectionType, val tasks: List<StudyTask>)

sealed interface TasksListState {
    data object Loading : TasksListState
    data class Content(val sections: List<TaskSection>) : TasksListState
    data class Empty(val filtered: Boolean) : TasksListState
    data class Error(@StringRes val messageRes: Int) : TasksListState
}

data class TasksUiState(
    val listState: TasksListState = TasksListState.Loading,
    val userName: String? = null,
    val stats: TaskStats = TaskStats(),
    val subjects: List<String> = DEFAULT_SUBJECTS,
    val selectedSubject: String? = null,
    val searchQuery: String = "",
    @StringRes val messageRes: Int? = null
) {
    companion object {
        val DEFAULT_SUBJECTS = listOf("Android", "Math", "Programming", "AI", "University", "Languages", "Cybersecurity")
    }
}
