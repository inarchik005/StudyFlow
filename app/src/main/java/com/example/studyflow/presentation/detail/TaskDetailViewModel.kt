package com.example.studyflow.presentation.detail

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyflow.R
import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.domain.usecase.DeleteTaskUseCase
import com.example.studyflow.domain.usecase.ObserveTasksUseCase
import com.example.studyflow.domain.usecase.ToggleFavoriteUseCase
import com.example.studyflow.domain.usecase.ToggleTaskDoneUseCase
import com.example.studyflow.domain.usecase.UpdateTaskUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TaskDetailState {
    data object Loading : TaskDetailState
    data class Content(val task: StudyTask) : TaskDetailState
    data object NotFound : TaskDetailState
    data class Error(@StringRes val messageRes: Int) : TaskDetailState
}

data class TaskDetailUiState(
    val state: TaskDetailState = TaskDetailState.Loading,
    val isDeleted: Boolean = false,
    @StringRes val messageRes: Int? = null
)

private data class DetailEvents(val isDeleted: Boolean = false, @StringRes val messageRes: Int? = null)

@OptIn(ExperimentalCoroutinesApi::class)
class TaskDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val observeTasks: ObserveTasksUseCase,
    private val toggleDone: ToggleTaskDoneUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val updateTask: UpdateTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
    analytics: AnalyticsTracker
) : ViewModel() {

    private val taskId: String = savedStateHandle.get<String>(TASK_ID_ARG).orEmpty()
    private val reloadTrigger = MutableStateFlow(0)
    private val events = MutableStateFlow(DetailEvents())

    private val taskState = reloadTrigger.flatMapLatest {
        observeTasks()
            .map<List<StudyTask>, TaskDetailState> { tasks ->
                tasks.firstOrNull { it.id == taskId }?.let { TaskDetailState.Content(it) } ?: TaskDetailState.NotFound
            }
            .onStart { emit(TaskDetailState.Loading) }
            .catch { e ->
                Log.e(TAG, "Failed to load the task", e)
                emit(TaskDetailState.Error(R.string.error_load_tasks))
            }
    }

    val uiState: StateFlow<TaskDetailUiState> = combine(taskState, events) { state, e ->
        TaskDetailUiState(state = state, isDeleted = e.isDeleted, messageRes = e.messageRes)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskDetailUiState())

    init {
        analytics.logScreenView("task_details")
    }

    fun onRetry() = reloadTrigger.update { it + 1 }

    fun onToggleDone() = withTask { toggleDone(it) }

    fun onToggleFavorite() = withTask { toggleFavorite(it) }

    fun onSave(title: String, subject: String, dueDateMillis: Long?, description: String) =
        withTask { updateTask(it.id, title, subject, dueDateMillis, description) }

    fun onDelete() = withTask {
        events.update { e -> e.copy(isDeleted = true) }
        deleteTask(it.id)
    }

    fun onMessageShown() = events.update { it.copy(messageRes = null) }

    private fun withTask(action: suspend (StudyTask) -> Unit) {
        val task = (uiState.value.state as? TaskDetailState.Content)?.task ?: return
        viewModelScope.launch {
            try {
                action(task)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Action failed", e)
                events.update { it.copy(messageRes = R.string.error_save_task) }
            }
        }
    }

    companion object {
        const val TASK_ID_ARG = "taskId"
        private const val TAG = "TaskDetailViewModel"
    }
}
