package com.example.studyflow.presentation.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyflow.R
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.domain.model.TaskStats
import com.example.studyflow.presentation.components.AppCard
import com.example.studyflow.presentation.components.EmptyState
import com.example.studyflow.presentation.components.ErrorState
import com.example.studyflow.presentation.components.LoadingState
import com.example.studyflow.presentation.components.SectionLabel
import com.example.studyflow.presentation.components.TaskEditorDialog
import com.example.studyflow.presentation.components.TaskRow
import com.example.studyflow.presentation.components.formatToday
import com.example.studyflow.ui.theme.Spacing
import com.example.studyflow.ui.theme.StudyFlowTheme

@Composable
fun TasksRoute(
    viewModel: TasksViewModel,
    onTaskClick: (String) -> Unit,
    onLibraryClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TasksScreen(
        uiState = uiState,
        onSearchChange = viewModel::onSearchChange,
        onSubjectSelected = viewModel::onSubjectSelected,
        onToggleDone = viewModel::onToggleDone,
        onToggleFavorite = viewModel::onToggleFavorite,
        onAddTask = viewModel::onAddTask,
        onRetry = viewModel::onRetry,
        onMessageShown = viewModel::onMessageShown,
        onTaskClick = onTaskClick,
        onLibraryClick = onLibraryClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    uiState: TasksUiState,
    onSearchChange: (String) -> Unit,
    onSubjectSelected: (String?) -> Unit,
    onToggleDone: (StudyTask) -> Unit,
    onToggleFavorite: (StudyTask) -> Unit,
    onAddTask: (String, String, Long?, String) -> Unit,
    onRetry: () -> Unit,
    onMessageShown: () -> Unit,
    onTaskClick: (String) -> Unit,
    onLibraryClick: () -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val message = uiState.messageRes?.let { stringResource(it) }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = formatToday(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = uiState.userName?.substringBefore(' ')?.let { stringResource(R.string.greeting_name, it) }
                                ?: stringResource(R.string.greeting_default),
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_task_title))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = Spacing.ScreenHorizontal, end = Spacing.ScreenHorizontal, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small)
        ) {
            item(key = "progress") { ProgressCard(uiState.stats) }
            item(key = "search") {
                TextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Search),
                    shape = MaterialTheme.shapes.medium,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.Small)
                )
            }
            item(key = "subjects") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                    item(key = "all") {
                        FilterChip(
                            selected = uiState.selectedSubject == null,
                            onClick = { onSubjectSelected(null) },
                            label = { Text(stringResource(R.string.category_all)) }
                        )
                    }
                    items(uiState.subjects, key = { it }) { subject ->
                        FilterChip(
                            selected = uiState.selectedSubject == subject,
                            onClick = { onSubjectSelected(subject) },
                            label = { Text(subject) }
                        )
                    }
                }
            }

            when (val state = uiState.listState) {
                TasksListState.Loading -> item(key = "loading") { LoadingState() }
                is TasksListState.Error -> item(key = "error") {
                    ErrorState(icon = Icons.Outlined.WifiOff, messageRes = state.messageRes, onRetry = onRetry)
                }
                is TasksListState.Empty -> item(key = "empty") {
                    if (state.filtered) {
                        EmptyState(Icons.Outlined.SearchOff, R.string.empty_filtered_title, R.string.empty_filtered_body)
                    } else {
                        EmptyState(Icons.Outlined.Inbox, R.string.empty_tasks_title, R.string.empty_tasks_body) {
                            OutlinedButton(onClick = onLibraryClick) { Text(stringResource(R.string.open_library)) }
                        }
                    }
                }
                is TasksListState.Content -> state.sections.forEach { section ->
                    item(key = "header-${section.type}") {
                        SectionLabel(
                            text = stringResource(section.type.titleRes()),
                            color = if (section.type == SectionType.OVERDUE) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.animateItem()
                        )
                    }
                    items(section.tasks, key = { it.id }) { task ->
                        TaskRow(
                            task = task,
                            onClick = { onTaskClick(task.id) },
                            onToggleDone = { onToggleDone(task) },
                            onToggleFavorite = { onToggleFavorite(task) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        TaskEditorDialog(
            titleRes = R.string.add_task_title,
            confirmRes = R.string.button_add,
            subjects = uiState.subjects,
            onConfirm = { title, subject, dueDate, description ->
                onAddTask(title, subject, dueDate, description)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

private fun SectionType.titleRes(): Int = when (this) {
    SectionType.OVERDUE -> R.string.section_overdue
    SectionType.TODAY -> R.string.section_today
    SectionType.UPCOMING -> R.string.section_upcoming
    SectionType.DONE -> R.string.section_done
}

@Composable
private fun ProgressCard(stats: TaskStats) {
    AppCard(modifier = Modifier.padding(top = Spacing.Small)) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = Spacing.Medium),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.progress_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    stringResource(R.string.progress_done, stats.done, stats.total),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LinearProgressIndicator(
                progress = { stats.progress },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
                Text(
                    stringResource(R.string.progress_overdue, stats.overdue),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (stats.overdue > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    stringResource(R.string.progress_today, stats.dueToday),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private val previewTasks = listOf(
    StudyTask("1", "Statistics exercises", "Math", "", "", "Medium", dueDateMillis = 0L),
    StudyTask("2", "Android final presentation", "Android", "", "", "High", favorite = true),
    StudyTask("3", "Review Kotlin coroutines", "Programming", "", "", "Medium", done = true)
)

@Composable
private fun TasksPreview(state: TasksListState, dark: Boolean = false) {
    StudyFlowTheme(darkTheme = dark) {
        TasksScreen(
            uiState = TasksUiState(listState = state, userName = "Inara", stats = TaskStats(12, 5, 1, 2)),
            onSearchChange = {}, onSubjectSelected = {}, onToggleDone = {}, onToggleFavorite = {},
            onAddTask = { _, _, _, _ -> }, onRetry = {}, onMessageShown = {}, onTaskClick = {}, onLibraryClick = {}
        )
    }
}

@Preview(name = "Content", showBackground = true)
@Composable
fun TasksContentPreview() = TasksPreview(
    TasksListState.Content(
        listOf(
            TaskSection(SectionType.OVERDUE, previewTasks.take(1)),
            TaskSection(SectionType.UPCOMING, previewTasks.subList(1, 2)),
            TaskSection(SectionType.DONE, previewTasks.takeLast(1))
        )
    )
)

@Preview(name = "Content dark", showBackground = true)
@Composable
fun TasksDarkPreview() = TasksPreview(TasksListState.Content(listOf(TaskSection(SectionType.UPCOMING, previewTasks))), dark = true)

@Preview(name = "Empty", showBackground = true)
@Composable
fun TasksEmptyPreview() = TasksPreview(TasksListState.Empty(filtered = false))

@Preview(name = "Error", showBackground = true)
@Composable
fun TasksErrorPreview() = TasksPreview(TasksListState.Error(R.string.error_no_internet))
