package com.example.studyflow.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studyflow.R
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.ui.theme.Spacing

@Composable
fun DoneCircle(done: Boolean, overdue: Boolean, onClick: () -> Unit) {
    val description = stringResource(if (done) R.string.mark_not_done else R.string.mark_done)
    IconButton(onClick = onClick, modifier = Modifier.semantics { contentDescription = description }) {
        val colors = MaterialTheme.colorScheme
        if (done) {
            Box(
                modifier = Modifier.size(24.dp).background(colors.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(16.dp))
            }
        } else {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .border(2.dp, if (overdue) colors.error else colors.outline, CircleShape)
            )
        }
    }
}

@Composable
fun TaskRow(
    task: StudyTask,
    onClick: () -> Unit,
    onToggleDone: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val overdue = task.isOverdue()
    val colors = MaterialTheme.colorScheme
    AppCard(modifier = modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(start = Spacing.XSmall, end = Spacing.XSmall, top = Spacing.XSmall, bottom = Spacing.XSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DoneCircle(done = task.done, overdue = overdue, onClick = onToggleDone)
            Column(
                modifier = Modifier.weight(1f).padding(vertical = Spacing.Small),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (task.done) colors.onSurfaceVariant else colors.onSurface,
                    textDecoration = if (task.done) TextDecoration.LineThrough else null,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!task.done) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small), verticalAlignment = Alignment.CenterVertically) {
                        SubjectTag(task.subject)
                        Text(
                            text = if (task.priority == "High") {
                                stringResource(R.string.due_with_priority, dueLabel(task), task.priority)
                            } else {
                                dueLabel(task)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (overdue) colors.error else colors.onSurfaceVariant
                        )
                    }
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (task.favorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = stringResource(if (task.favorite) R.string.favorite_remove else R.string.favorite_add),
                    tint = if (task.favorite) colors.tertiary else colors.outline
                )
            }
        }
    }
}
