package com.example.studyflow.domain.usecase

import com.example.studyflow.domain.repository.TaskRepository

class UpdateTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(id: String, title: String, subject: String, dueDateMillis: Long?, description: String) {
        require(title.isNotBlank()) { "Title is empty" }
        repository.updateTask(id, title.trim(), subject, dueDateMillis, description.trim())
    }
}
