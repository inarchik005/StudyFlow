package com.example.studyflow.domain.model

data class TaskStats(
    val total: Int = 0,
    val done: Int = 0,
    val overdue: Int = 0,
    val dueToday: Int = 0
) {
    val toDo: Int get() = total - done
    val progress: Float get() = if (total == 0) 0f else done.toFloat() / total

    companion object {
        fun from(tasks: List<StudyTask>, todayMillis: Long = DueDates.todayMillis()) = TaskStats(
            total = tasks.size,
            done = tasks.count { it.done },
            overdue = tasks.count { it.isOverdue(todayMillis) },
            dueToday = tasks.count { it.isDueToday(todayMillis) }
        )
    }
}
