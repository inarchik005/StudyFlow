package com.example.studyflow.domain.usecase

import com.example.studyflow.domain.model.TaskStats
import com.example.studyflow.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveTaskStatsUseCase(private val repository: TaskRepository) {
    operator fun invoke(): Flow<TaskStats> = repository.observeTasks().map { TaskStats.from(it) }
}
