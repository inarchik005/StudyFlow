package com.example.studyflow.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.studyflow.R
import com.example.studyflow.domain.model.StudyTask
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun formatDueDate(millis: Long): String {
    val format = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.format(Date(millis))
}

@Composable
fun dueText(task: StudyTask): String =
    task.dueDateMillis?.let { formatDueDate(it) }
        ?: task.deadline.ifBlank { stringResource(R.string.due_none) }
