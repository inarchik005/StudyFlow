package com.example.studyflow.data.repository

import com.example.studyflow.data.local.SampleTaskDao
import com.example.studyflow.data.local.SampleTaskEntity
import com.example.studyflow.data.remote.TaskApi
import com.example.studyflow.data.remote.TaskDto
import com.example.studyflow.domain.model.SampleTask
import com.example.studyflow.domain.repository.SampleTaskRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SampleTaskRepositoryImpl(
    private val api: TaskApi,
    private val dao: SampleTaskDao,
    private val ioDispatcher: CoroutineDispatcher
) : SampleTaskRepository {

    override fun observeSamples(): Flow<List<SampleTask>> =
        dao.observeAll().map { entities -> entities.map { it.toSampleTask() } }

    override suspend fun refresh() = withContext(ioDispatcher) {
        val entities = api.getTasks().mapIndexed { index, dto -> dto.toEntity(dueInDays = index + 1) }
        dao.replaceAll(entities)
    }

    private fun TaskDto.toEntity(dueInDays: Int) = SampleTaskEntity(
        id = id,
        title = title ?: "Untitled task",
        subject = subject ?: "Other",
        description = description ?: "",
        priority = priority ?: "Medium",
        dueInDays = dueInDays
    )

    private fun SampleTaskEntity.toSampleTask() = SampleTask(
        id = id,
        title = title,
        subject = subject,
        description = description,
        priority = priority,
        dueInDays = dueInDays
    )
}
