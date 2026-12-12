package com.example.studyflow.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import com.example.studyflow.InfoRow
import com.example.studyflow.R
import com.example.studyflow.Spacing
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.ui.theme.GradientTopAppBar
import com.example.studyflow.ui.theme.StudyFlowTheme

@Composable
fun DetailScreen(
    task: StudyTask,
    isFavorite: Boolean,
    categories: List<String>,
    onFavoriteClick: () -> Unit,
    onDoneChange: (Boolean) -> Unit,
    onSave: (title: String, subject: String, dueDateMillis: Long?, description: String) -> Unit,
    onDelete: () -> Unit,
    onBackClick: () -> Unit
) {
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    val overdue = task.isOverdue()

    Scaffold(
        topBar = {
            GradientTopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text(
                            text = stringResource(R.string.icon_back),
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onFavoriteClick) {
                        Text(
                            text = stringResource(if (isFavorite) R.string.icon_star_filled else R.string.icon_star_empty),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.Medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.Medium),
                    verticalArrangement = Arrangement.spacedBy(Spacing.Small)
                ) {
                    Text(
                        text = task.subject,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.headlineMedium,
                        textDecoration = if (task.done) TextDecoration.LineThrough else null
                    )
                    Text(
                        text = when {
                            task.done -> stringResource(R.string.status_done)
                            overdue -> stringResource(R.string.status_overdue)
                            else -> stringResource(R.string.status_in_progress)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            task.done -> MaterialTheme.colorScheme.primary
                            overdue -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            InfoRow(label = stringResource(R.string.label_deadline), value = dueText(task))
            HorizontalDivider()
            InfoRow(label = stringResource(R.string.label_priority), value = task.priority)

            if (task.description.isNotBlank()) {
                HorizontalDivider()
                Text(text = task.description, style = MaterialTheme.typography.bodyLarge)
            }

            Button(
                onClick = { onDoneChange(!task.done) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(if (task.done) R.string.mark_not_done else R.string.mark_done))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                OutlinedButton(
                    onClick = { showEditor = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.button_edit))
                }
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.button_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showEditor) {
        TaskEditorDialog(
            titleRes = R.string.edit_task_title,
            confirmRes = R.string.button_save,
            categories = categories,
            initialTitle = task.title,
            initialSubject = if (task.subject in categories) task.subject else categories.first(),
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
                    Text(
                        text = stringResource(R.string.button_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    StudyFlowTheme {
        DetailScreen(
            task = previewTasks.first().copy(dueDateMillis = 1_797_120_000_000),
            isFavorite = false,
            categories = listOf("Android", "Math"),
            onFavoriteClick = {}, onDoneChange = {}, onSave = { _, _, _, _ -> },
            onDelete = {}, onBackClick = {}
        )
    }
}
