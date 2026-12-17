package com.example.studyflow.presentation.library

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyflow.R
import com.example.studyflow.domain.model.DueDates
import com.example.studyflow.domain.model.SampleTask
import com.example.studyflow.domain.repository.SampleTaskRepository
import com.example.studyflow.domain.usecase.AddTaskUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface LibraryListState {
    data object Loading : LibraryListState
    data class Content(val samples: List<SampleTask>) : LibraryListState
    data object Empty : LibraryListState
    data class Error(@StringRes val messageRes: Int) : LibraryListState
}

data class LibraryUiState(
    val listState: LibraryListState = LibraryListState.Loading,
    val isOffline: Boolean = false,
    val isRefreshing: Boolean = false,
    val addedIds: Set<Int> = emptySet(),
    @StringRes val messageRes: Int? = null
)

private sealed interface RefreshState {
    data object Running : RefreshState
    data object Done : RefreshState
    data class Failed(@StringRes val messageRes: Int) : RefreshState
}

private data class LibraryEvents(val addedIds: Set<Int> = emptySet(), @StringRes val messageRes: Int? = null)

class LibraryViewModel(
    private val repository: SampleTaskRepository,
    private val addTask: AddTaskUseCase,
    private val analytics: com.example.studyflow.domain.analytics.AnalyticsTracker
) : ViewModel() {

    private val refreshState = MutableStateFlow<RefreshState>(RefreshState.Running)
    private val events = MutableStateFlow(LibraryEvents())

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.observeSamples().catch { e ->
            Log.e(TAG, "Failed to read the cache", e)
            emit(emptyList())
        },
        refreshState,
        events
    ) { samples, refresh, e ->
        val listState = when {
            samples.isNotEmpty() -> LibraryListState.Content(samples)
            refresh is RefreshState.Running -> LibraryListState.Loading
            refresh is RefreshState.Failed -> LibraryListState.Error(refresh.messageRes)
            else -> LibraryListState.Empty
        }
        LibraryUiState(
            listState = listState,
            isOffline = refresh is RefreshState.Failed && samples.isNotEmpty(),
            isRefreshing = refresh is RefreshState.Running && samples.isNotEmpty(),
            addedIds = e.addedIds,
            messageRes = e.messageRes
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    init {
        analytics.logScreenView("library")
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            refreshState.value = RefreshState.Running
            try {
                repository.refresh()
                refreshState.value = RefreshState.Done
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Refresh failed", e)
                val messageRes = if (e is IOException) R.string.error_no_internet else R.string.error_load_tasks
                refreshState.value = RefreshState.Failed(messageRes)
            }
        }
    }

    fun onAdd(sample: SampleTask) {
        viewModelScope.launch {
            try {
                addTask(
                    title = sample.title,
                    subject = sample.subject,
                    dueDateMillis = DueDates.daysFromToday(sample.dueInDays),
                    description = sample.description,
                    priority = sample.priority
                )
                events.update { it.copy(addedIds = it.addedIds + sample.id, messageRes = R.string.message_task_added) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Add failed", e)
                events.update { it.copy(messageRes = R.string.error_save_task) }
            }
        }
    }

    fun onMessageShown() = events.update { it.copy(messageRes = null) }

    private companion object {
        const val TAG = "LibraryViewModel"
    }
}
