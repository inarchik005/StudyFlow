package com.example.studyflow.presentation.tasks

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyflow.R
import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.example.studyflow.domain.model.DueDates
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.domain.model.TaskStats
import com.example.studyflow.domain.repository.AuthRepository
import com.example.studyflow.domain.usecase.AddTaskUseCase
import com.example.studyflow.domain.usecase.ObserveTasksUseCase
import com.example.studyflow.domain.usecase.ToggleFavoriteUseCase
import com.example.studyflow.domain.usecase.ToggleTaskDoneUseCase
import com.google.firebase.firestore.FirebaseFirestoreException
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

private sealed interface TasksResult {
    data object Loading : TasksResult
    data class Loaded(val tasks: List<StudyTask>) : TasksResult
    data class Failed(@StringRes val messageRes: Int) : TasksResult
}

private data class TasksFilters(
    val searchQuery: String = "",
    val selectedSubject: String? = null,
    @StringRes val messageRes: Int? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel(
    private val observeTasks: ObserveTasksUseCase,
    private val addTask: AddTaskUseCase,
    private val toggleDone: ToggleTaskDoneUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    authRepository: AuthRepository,
    analytics: AnalyticsTracker
) : ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)
    private val filters = MutableStateFlow(TasksFilters())

    private val tasksResult = reloadTrigger.flatMapLatest {
        observeTasks()
            .map<List<StudyTask>, TasksResult> { TasksResult.Loaded(it) }
            .onStart { emit(TasksResult.Loading) }
            .catch { e ->
                Log.e(TAG, "Failed to observe tasks", e)
                emit(TasksResult.Failed(e.toLoadErrorRes()))
            }
    }

    val uiState: StateFlow<TasksUiState> = combine(
        tasksResult,
        filters,
        authRepository.userName
    ) { result, f, name ->
        val tasks = (result as? TasksResult.Loaded)?.tasks.orEmpty()
        TasksUiState(
            listState = buildListState(result, f),
            userName = name,
            stats = TaskStats.from(tasks),
            subjects = (TasksUiState.DEFAULT_SUBJECTS + tasks.map { it.subject }).distinct(),
            selectedSubject = f.selectedSubject,
            searchQuery = f.searchQuery,
            messageRes = f.messageRes
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasksUiState())

    init {
        analytics.logScreenView("tasks")
    }

    fun onRetry() = reloadTrigger.update { it + 1 }

    fun onSearchChange(query: String) = filters.update { it.copy(searchQuery = query) }

    fun onSubjectSelected(subject: String?) = filters.update { it.copy(selectedSubject = subject) }

    fun onToggleDone(task: StudyTask) = runAction { toggleDone(task) }

    fun onToggleFavorite(task: StudyTask) = runAction { toggleFavorite(task) }

    fun onAddTask(title: String, subject: String, dueDateMillis: Long?, description: String) {
        if (title.isBlank()) {
            showMessage(R.string.error_empty_title)
            return
        }
        runAction {
            addTask(title, subject, dueDateMillis, description)
            showMessage(R.string.message_task_added)
        }
    }

    fun onMessageShown() = filters.update { it.copy(messageRes = null) }

    private fun runAction(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Action failed", e)
                showMessage(R.string.error_save_task)
            }
        }
    }

    private fun showMessage(@StringRes messageRes: Int) = filters.update { it.copy(messageRes = messageRes) }

    private fun buildListState(result: TasksResult, f: TasksFilters): TasksListState = when (result) {
        TasksResult.Loading -> TasksListState.Loading
        is TasksResult.Failed -> TasksListState.Error(result.messageRes)
        is TasksResult.Loaded -> {
            val query = f.searchQuery.trim()
            val filtered = result.tasks.filter { task ->
                (f.selectedSubject == null || task.subject == f.selectedSubject) &&
                    (query.isEmpty() || task.title.contains(query, ignoreCase = true))
            }
            if (filtered.isEmpty()) {
                TasksListState.Empty(filtered = result.tasks.isNotEmpty())
            } else {
                TasksListState.Content(groupIntoSections(filtered))
            }
        }
    }

    private fun groupIntoSections(tasks: List<StudyTask>): List<TaskSection> {
        val today = DueDates.todayMillis()
        val byDue = compareBy<StudyTask> { it.dueDateMillis ?: Long.MAX_VALUE }
        val open = tasks.filterNot { it.done }
        return listOf(
            TaskSection(SectionType.OVERDUE, open.filter { it.isOverdue(today) }.sortedWith(byDue)),
            TaskSection(SectionType.TODAY, open.filter { it.dueDateMillis == today }),
            TaskSection(
                SectionType.UPCOMING,
                open.filter { it.dueDateMillis == null || it.dueDateMillis > today }.sortedWith(byDue)
            ),
            TaskSection(SectionType.DONE, tasks.filter { it.done })
        ).filter { it.tasks.isNotEmpty() }
    }

    @StringRes
    private fun Throwable.toLoadErrorRes(): Int = when {
        this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            R.string.error_permission
        this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.UNAVAILABLE ->
            R.string.error_no_internet
        else -> R.string.error_load_tasks
    }

    private companion object {
        const val TAG = "TasksViewModel"
    }
}
