package com.example.studyflow.domain.usecase

import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.domain.repository.TaskRepository

class ToggleTaskDoneUseCase(
    private val repository: TaskRepository,
    private val analytics: AnalyticsTracker
) {
    suspend operator fun invoke(task: StudyTask) {
        val done = !task.done
        repository.setDone(task.id, done)
        if (done) analytics.logTaskCompleted(task.priority)
    }
}
