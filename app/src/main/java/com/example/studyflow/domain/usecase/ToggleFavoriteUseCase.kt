package com.example.studyflow.domain.usecase

import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.domain.repository.TaskRepository

class ToggleFavoriteUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: StudyTask) {
        repository.setFavorite(task.id, !task.favorite)
    }
}
