package com.example.studyflow.domain.repository

import com.example.studyflow.domain.model.StudyTask
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<StudyTask>>
    suspend fun addTask(title: String, subject: String, dueDateMillis: Long?, description: String, priority: String)
    suspend fun updateTask(id: String, title: String, subject: String, dueDateMillis: Long?, description: String)
    suspend fun setDone(id: String, done: Boolean)
    suspend fun setFavorite(id: String, favorite: Boolean)
    suspend fun deleteTask(id: String)
}
