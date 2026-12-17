package com.example.studyflow.domain.model

data class StudyTask(
    val id: String,
    val title: String,
    val subject: String,
    val deadline: String,
    val description: String,
    val priority: String,
    val done: Boolean = false,
    val favorite: Boolean = false,
    val dueDateMillis: Long? = null
) {
    fun isOverdue(todayMillis: Long = DueDates.todayMillis()): Boolean =
        !done && dueDateMillis != null && dueDateMillis < todayMillis

    fun isDueToday(todayMillis: Long = DueDates.todayMillis()): Boolean =
        !done && dueDateMillis == todayMillis
}
