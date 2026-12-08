package com.example.studyflow.domain.repository

import com.example.studyflow.domain.model.StudyTask
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<StudyTask>>
    suspend fun addTask(title: String, subject: String, deadline: String)
    suspend fun setDone(id: String, done: Boolean)
    suspend fun deleteTask(id: String)
    suspend fun importSampleTasks(): Int
}
