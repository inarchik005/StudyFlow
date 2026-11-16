package com.example.studyflow.domain.repository

import com.example.studyflow.domain.model.StudyTask

interface TaskRepository {
    suspend fun getTasks(): List<StudyTask>
}
