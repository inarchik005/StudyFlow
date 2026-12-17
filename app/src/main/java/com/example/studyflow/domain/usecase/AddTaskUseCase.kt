package com.example.studyflow.domain.usecase

import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.example.studyflow.domain.repository.TaskRepository

class AddTaskUseCase(
    private val repository: TaskRepository,
    private val analytics: AnalyticsTracker
) {
    suspend operator fun invoke(
        title: String,
        subject: String,
        dueDateMillis: Long?,
        description: String,
        priority: String = DEFAULT_PRIORITY
    ) {
        require(title.isNotBlank()) { "Title is empty" }
        repository.addTask(title.trim(), subject, dueDateMillis, description.trim(), priority)
        analytics.logTaskCreated(subject)
    }

    companion object {
        const val DEFAULT_PRIORITY = "Medium"
    }
}
