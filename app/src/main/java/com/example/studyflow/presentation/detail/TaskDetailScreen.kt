package com.example.studyflow.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyflow.R
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.presentation.components.AppCard
import com.example.studyflow.presentation.components.EmptyState
import com.example.studyflow.presentation.components.ErrorState
import com.example.studyflow.presentation.components.InfoRow
import com.example.studyflow.presentation.components.LoadingState
import com.example.studyflow.presentation.components.SectionLabel
import com.example.studyflow.presentation.components.StatusTag
import com.example.studyflow.presentation.components.SubjectTag
import com.example.studyflow.presentation.components.TaskEditorDialog
import com.example.studyflow.presentation.components.dueLabel
import com.example.studyflow.presentation.tasks.TasksUiState
import com.example.studyflow.ui.theme.Spacing
import com.example.studyflow.ui.theme.StudyFlowTheme

@Composable
fun TaskDetailRoute(
    viewModel: TaskDetailViewModel,
    onBack: () -> Unit,
    onFocusClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onBack()
    }

    TaskDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        onToggleDone = viewModel::onToggleDone,
        onToggleFavorite = viewModel::onToggleFavorite,
        onSave = viewModel::onSave,
        onDelete = viewModel::onDelete,
        onFocusClick = onFocusClick,
        onMessageShown = viewModel::onMessageShown
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleDone: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSave: (String, String, Long?, String) -> Unit,
    onDelete: () -> Unit,
    onFocusClick: (String) -> Unit,
    onMessageShown: () -> Unit
) {
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val message = uiState.messageRes?.let { stringResource(it) }
    val task = (uiState.state as? TaskDetailState.Content)?.task

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.detail_title), style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.button_back))
                    }
                },
                actions = {
                    if (task != null) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (task.favorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = stringResource(if (task.favorite) R.string.favorite_remove else R.string.favorite_add),
                                tint = if (task.favorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.ScreenHorizontal, vertical = Spacing.Small),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            when (val state = uiState.state) {
                TaskDetailState.Loading -> LoadingState()
                is TaskDetailState.Error -> ErrorState(Icons.Outlined.WifiOff, state.messageRes, onRetry)
                TaskDetailState.NotFound -> EmptyState(Icons.Outlined.SearchOff, R.string.task_not_found_title, R.string.task_not_found_body)
                is TaskDetailState.Content -> TaskDetailContent(
                    task = state.task,
                    onFocusClick = { onFocusClick(state.task.title) },
                    onToggleDone = onToggleDone,
                    onEditClick = { showEditor = true },
                    onDeleteClick = { showDeleteConfirm = true }
                )
            }
        }
    }

    if (showEditor && task != null) {
        TaskEditorDialog(
            titleRes = R.string.edit_task_title,
            confirmRes = R.string.button_save,
            subjects = (TasksUiState.DEFAULT_SUBJECTS + task.subject).distinct(),
            initialTitle = task.title,
            initialSubject = task.subject,
            initialDueDate = task.dueDateMillis,
            initialDescription = task.description,
            onConfirm = { title, subject, dueDate, description ->
                onSave(title, subject, dueDate, description)
                showEditor = false
            },
            onDismiss = { showEditor = false }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) {
                    Text(stringResource(R.string.button_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(stringResource(R.string.button_cancel)) }
            }
        )
    }
}

@Composable
private fun TaskDetailContent(
    task: StudyTask,
    onFocusClick: () -> Unit,
    onToggleDone: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val overdue = task.isOverdue()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            SubjectTag(task.subject)
            when {
                task.done -> StatusTag(stringResource(R.string.status_done), colors.primaryContainer, colors.onPrimaryContainer)
                overdue -> StatusTag(stringResource(R.string.status_overdue), colors.errorContainer, colors.onErrorContainer)
                else -> StatusTag(stringResource(R.string.status_in_progress), colors.primaryContainer, colors.onPrimaryContainer)
            }
        }
        Text(
            text = task.title,
            style = MaterialTheme.typography.headlineSmall,
            textDecoration = if (task.done) TextDecoration.LineThrough else null
        )
    }

    AppCard {
        Column {
            InfoRow(
                icon = Icons.Outlined.CalendarToday,
                label = stringResource(R.string.label_deadline),
                value = dueLabel(task),
                valueColor = if (overdue) colors.error else colors.onSurface
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = Spacing.Medium), color = colors.outlineVariant)
            InfoRow(icon = Icons.Outlined.Flag, label = stringResource(R.string.label_priority), value = task.priority)
        }
    }

    if (task.description.isNotBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.XSmall)) {
            SectionLabel(stringResource(R.string.label_notes))
            Text(task.description, style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
        }
    }

    Spacer(modifier = Modifier.height(Spacing.Small))

    if (!task.done) {
        OutlinedButton(
            onClick = onFocusClick,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Icon(Icons.Outlined.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(stringResource(R.string.focus_on_task), modifier = Modifier.padding(start = Spacing.Small))
        }
    }
    Button(
        onClick = onToggleDone,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(
            stringResource(if (task.done) R.string.mark_not_done else R.string.mark_done),
            modifier = Modifier.padding(start = Spacing.Small)
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilledTonalButton(
            onClick = onEditClick,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(stringResource(R.string.button_edit), modifier = Modifier.padding(start = Spacing.Small))
        }
        FilledTonalButton(
            onClick = onDeleteClick,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.errorContainer,
                contentColor = colors.onErrorContainer
            )
        ) {
            Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(stringResource(R.string.button_delete), modifier = Modifier.padding(start = Spacing.Small))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskDetailPreview() {
    StudyFlowTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState(
                state = TaskDetailState.Content(
                    StudyTask("1", "Android final presentation", "Android", "", "Slides and live demo.", "High", favorite = true)
                )
            ),
            onBack = {}, onRetry = {}, onToggleDone = {}, onToggleFavorite = {},
            onSave = { _, _, _, _ -> }, onDelete = {}, onFocusClick = {}, onMessageShown = {}
        )
    }
}
