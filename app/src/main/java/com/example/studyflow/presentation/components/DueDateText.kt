package com.example.studyflow.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.studyflow.R
import com.example.studyflow.domain.model.DueDates
import com.example.studyflow.domain.model.StudyTask
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun formatDueDate(millis: Long): String {
    val format = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.format(Date(millis))
}

fun formatToday(): String = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())

@Composable
fun dueLabel(task: StudyTask): String {
    val millis = task.dueDateMillis
        ?: return task.deadline.ifBlank { stringResource(R.string.due_none) }
    return when (DueDates.daysUntil(millis)) {
        0L -> stringResource(R.string.due_today)
        1L -> stringResource(R.string.due_tomorrow)
        -1L -> stringResource(R.string.due_yesterday)
        else -> formatDueDate(millis)
    }
}
