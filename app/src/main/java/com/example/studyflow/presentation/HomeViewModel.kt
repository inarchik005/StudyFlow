package com.example.studyflow.presentation

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyflow.R
import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.domain.repository.TaskRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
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
import java.io.IOException

private data class HomeControls(
    val searchQuery: String = "",
    val selectedCategory: String = ALL_CATEGORY,
    val favoriteTaskIds: Set<String> = emptySet(),
    val isImporting: Boolean = false,
    @StringRes val messageRes: Int? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: TaskRepository,
    private val analytics: AnalyticsTracker
) : ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)
    private val controls = MutableStateFlow(HomeControls())

    private val tasksState: Flow<TasksState> = reloadTrigger.flatMapLatest {
        repository.observeTasks()
            .map<List<StudyTask>, TasksState> { tasks -> TasksState.Success(tasks) }
            .onStart { emit(TasksState.Loading) }
            .catch { e ->
                Log.e("HomeViewModel", "Failed to observe tasks", e)
                emit(TasksState.Error(e.toLoadErrorRes()))
            }
    }

    val uiState: StateFlow<HomeUiState> = combine(tasksState, controls) { tasks, c ->
        HomeUiState(
            tasksState = tasks,
            visibleTasks = filterTasks(tasks, c),
            searchQuery = c.searchQuery,
            selectedCategory = c.selectedCategory,
            favoriteTaskIds = c.favoriteTaskIds,
            isImporting = c.isImporting,
            messageRes = c.messageRes
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onRetry() {
        reloadTrigger.update { it + 1 }
    }

    fun onSearchChange(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelected(category: String) {
        controls.update { it.copy(selectedCategory = category) }
    }

    fun onFavouriteClick(taskId: String) {
        controls.update { c ->
            val favorites = c.favoriteTaskIds.toMutableSet()
            if (taskId in favorites) favorites.remove(taskId) else favorites.add(taskId)
            c.copy(favoriteTaskIds = favorites)
        }
    }

    fun onAddTask(title: String, subject: String, dueDateMillis: Long?, description: String) {
        if (title.isBlank()) {
            showMessage(R.string.error_empty_title)
            return
        }
        runAction {
            repository.addTask(title.trim(), subject, dueDateMillis, description.trim())
            analytics.logTaskCreated(subject)
        }
    }

    fun onUpdateTask(id: String, title: String, subject: String, dueDateMillis: Long?, description: String) {
        if (title.isBlank()) {
            showMessage(R.string.error_empty_title)
            return
        }
        runAction {
            repository.updateTask(id, title.trim(), subject, dueDateMillis, description.trim())
        }
    }

    fun onDoneChange(task: StudyTask, done: Boolean) {
        runAction {
            repository.setDone(task.id, done)
            if (done) analytics.logTaskCompleted(task.priority)
        }
    }

    fun onDeleteTask(taskId: String) {
        runAction { repository.deleteTask(taskId) }
    }

    fun onImportSampleTasks() {
        viewModelScope.launch {
            controls.update { it.copy(isImporting = true) }
            try {
                repository.importSampleTasks()
                controls.update { it.copy(isImporting = false, messageRes = R.string.message_imported) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Import failed", e)
                val messageRes = if (e is IOException) R.string.error_no_internet else R.string.error_import
                controls.update { it.copy(isImporting = false, messageRes = messageRes) }
            }
        }
    }

    fun onMessageShown() {
        controls.update { it.copy(messageRes = null) }
    }

    fun getTask(taskId: String): StudyTask? {
        val state = uiState.value.tasksState
        return (state as? TasksState.Success)?.tasks?.firstOrNull { it.id == taskId }
    }

    private fun runAction(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Action failed", e)
                showMessage(R.string.error_save_task)
            }
        }
    }

    private fun showMessage(@StringRes messageRes: Int) {
        controls.update { it.copy(messageRes = messageRes) }
    }

    private fun filterTasks(tasks: TasksState, c: HomeControls): List<StudyTask> {
        val allTasks = (tasks as? TasksState.Success)?.tasks ?: emptyList()
        val query = c.searchQuery.trim()
        return allTasks.filter { task ->
            (c.selectedCategory == ALL_CATEGORY || task.subject == c.selectedCategory) &&
                (query.isEmpty() || task.title.contains(query, ignoreCase = true) ||
                    task.subject.contains(query, ignoreCase = true))
        }.sortedWith(compareBy<StudyTask>({ it.done }, { it.dueDateMillis ?: Long.MAX_VALUE }))
    }

    @StringRes
    private fun Throwable.toLoadErrorRes(): Int =
        if (this is FirebaseFirestoreException &&
            code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        ) {
            R.string.error_permission
        } else {
            R.string.error_load_tasks
        }
}
