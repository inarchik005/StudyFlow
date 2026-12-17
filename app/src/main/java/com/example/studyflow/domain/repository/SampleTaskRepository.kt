package com.example.studyflow.domain.repository

import com.example.studyflow.domain.model.SampleTask
import kotlinx.coroutines.flow.Flow

interface SampleTaskRepository {
    fun observeSamples(): Flow<List<SampleTask>>
    suspend fun refresh()
}
