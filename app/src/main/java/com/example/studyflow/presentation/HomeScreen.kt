package com.example.studyflow.presentation

import com.example.studyflow.ui.theme.GradientTopAppBar
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyflow.CategoryChip
import com.example.studyflow.R
import com.example.studyflow.SectionHeader
import com.example.studyflow.Spacing
import com.example.studyflow.TaskCard
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.ui.theme.StudyFlowTheme

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    onTaskClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onTimerClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onSearchChange = viewModel::onSearchChange,
        onCategorySelected = viewModel::onCategorySelected,
        onFavouriteClick = viewModel::onFavouriteClick,
        onDoneChange = viewModel::onDoneChange,
        onDeleteTask = viewModel::onDeleteTask,
        onAddTask = viewModel::onAddTask,
        onImportSampleTasks = viewModel::onImportSampleTasks,
        onMessageShown = viewModel::onMessageShown,
        onRetry = viewModel::onRetry,
        onTaskClick = onTaskClick,
        onProfileClick = onProfileClick,
        onTimerClick = onTimerClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onFavouriteClick: (String) -> Unit,
    onDoneChange: (StudyTask, Boolean) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddTask: (String, String, String) -> Unit,
    onImportSampleTasks: () -> Unit,
    onMessageShown: () -> Unit,
    onRetry: () -> Unit,
    onTaskClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onTimerClick: () -> Unit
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
        topBar = {
            GradientTopAppBar(
                title = {
                    Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
                },
                actions = {
                    IconButton(onClick = onTimerClick) {
                        Text(text = stringResource(R.string.icon_timer), style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = onProfileClick) {
                        Text(text = stringResource(R.string.icon_profile), style = MaterialTheme.typography.titleLarge)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) {
                Text(text = stringResource(R.string.icon_add), style = MaterialTheme.typography.headlineSmall)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Spacing.Medium)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                label = { Text(stringResource(R.string.search_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            SectionHeader(title = stringResource(R.string.section_categories))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                items(uiState.categories) { category ->
                    CategoryChip(
                        category = if (category == ALL_CATEGORY) stringResource(R.string.category_all) else category,
                        selected = uiState.selectedCategory == category,
                        onClick = { onCategorySelected(category) }
                    )
                }
            }

            SectionHeader(title = stringResource(R.string.section_your_tasks))

            when (val state = uiState.tasksState) {
                TasksState.Loading -> LoadingState()
                is TasksState.Error -> ErrorState(messageRes = state.messageRes, onRetry = onRetry)
                is TasksState.Success -> {
                    if (uiState.visibleTasks.isEmpty()) {
                        EmptyState(
                            showImport = state.tasks.isEmpty(),
                            isImporting = uiState.isImporting,
                            onImportClick = onImportSampleTasks
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                            items(items = uiState.visibleTasks, key = { it.id }) { task ->
                                TaskCard(
                                    task = task,
                                    onClick = { onTaskClick(task.id) },
                                    isFavorite = task.id in uiState.favoriteTaskIds,
                                    onFavoriteClick = { onFavouriteClick(task.id) },
                                    onDoneChange = { done -> onDoneChange(task, done) },
                                    onDeleteClick = { onDeleteTask(task.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            categories = uiState.categories.filter { it != ALL_CATEGORY },
            onConfirm = { title, subject, deadline ->
                onAddTask(title, subject, deadline)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun AddTaskDialog(
    categories: List<String>,
    onConfirm: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var subject by rememberSaveable { mutableStateOf(categories.first()) }
    var deadline by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_task_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.field_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(R.string.label_subject),
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                    items(categories) { category ->
                        FilterChip(
                            selected = subject == category,
                            onClick = { subject = category },
                            label = { Text(category) }
                        )
                    }
                }
                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text(stringResource(R.string.label_deadline)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(title, subject, deadline) }) {
                Text(stringResource(R.string.button_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.button_cancel))
            }
        }
    )
}

@Composable
fun LoadingState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.Large),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorState(@StringRes messageRes: Int, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.Large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Small)
    ) {
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Button(onClick = onRetry) { Text(stringResource(R.string.button_retry)) }
    }
}

@Composable
fun EmptyState(
    showImport: Boolean = false,
    isImporting: Boolean = false,
    onImportClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.Large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
    ) {
        Text(
            text = stringResource(R.string.empty_tasks),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        if (showImport) {
            if (isImporting) {
                CircularProgressIndicator()
            } else {
                Button(onClick = onImportClick) {
                    Text(stringResource(R.string.import_sample_tasks))
                }
            }
        }
    }
}

val previewTasks = listOf(
    StudyTask("1", "Complete Android Development homework", "Android", "Nov 10",
        "Finish the Jetpack Compose screen and prepare the project for submission.", "High"),
    StudyTask("2", "Review Kotlin basics", "Programming", "Nov 11",
        "Review variables, functions, collections and null safety in Kotlin.", "Medium", done = true),
    StudyTask("3", "Prepare Deep Learning assignment", "AI", "Nov 12",
        "Complete the required exercises and check the final notebook.", "High")
)

@Composable
private fun HomePreview(uiState: HomeUiState) {
    StudyFlowTheme {
        HomeScreen(
            uiState = uiState,
            onSearchChange = {}, onCategorySelected = {}, onFavouriteClick = {},
            onDoneChange = { _, _ -> }, onDeleteTask = {}, onAddTask = { _, _, _ -> },
            onImportSampleTasks = {}, onMessageShown = {},
            onRetry = {}, onTaskClick = {}, onProfileClick = {}, onTimerClick = {}
        )
    }
}

@Preview(name = "Success", showBackground = true)
@Composable
fun HomeSuccessPreview() {
    HomePreview(HomeUiState(tasksState = TasksState.Success(previewTasks), visibleTasks = previewTasks))
}

@Preview(name = "Success dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeSuccessDarkPreview() {
    HomePreview(HomeUiState(tasksState = TasksState.Success(previewTasks), visibleTasks = previewTasks))
}

@Preview(name = "Loading", showBackground = true)
@Composable
fun HomeLoadingPreview() {
    HomePreview(HomeUiState(tasksState = TasksState.Loading))
}

@Preview(name = "Empty", showBackground = true)
@Composable
fun HomeEmptyPreview() {
    HomePreview(HomeUiState(tasksState = TasksState.Success(emptyList())))
}

@Preview(name = "Error", showBackground = true)
@Composable
fun HomeErrorPreview() {
    HomePreview(HomeUiState(tasksState = TasksState.Error(R.string.error_load_tasks)))
}
