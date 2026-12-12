package com.example.studyflow.data.repository

import com.example.studyflow.data.remote.TaskApi
import com.example.studyflow.data.remote.TaskDocument
import com.example.studyflow.data.remote.TaskDto
import com.example.studyflow.domain.model.DueDates
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.domain.repository.TaskRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date

class TaskRepositoryImpl(
    private val api: TaskApi,
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) : TaskRepository {

    private fun tasks(): CollectionReference = db.collection("users")
        .document(checkNotNull(auth.currentUser).uid)
        .collection("tasks")

    override fun observeTasks(): Flow<List<StudyTask>> =
        tasks().orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(TaskDocument::class.java).map { it.toStudyTask() }
            }

    override suspend fun addTask(title: String, subject: String, dueDateMillis: Long?, description: String) {
        val document = TaskDocument(
            title = title,
            subject = subject,
            dueDate = dueDateMillis?.toTimestamp(),
            description = description
        )
        tasks().add(document).await()
    }

    override suspend fun updateTask(
        id: String,
        title: String,
        subject: String,
        dueDateMillis: Long?,
        description: String
    ) {
        val changes = mapOf(
            "title" to title,
            "subject" to subject,
            "dueDate" to dueDateMillis?.toTimestamp(),
            "description" to description
        )
        tasks().document(id).update(changes).await()
    }

    override suspend fun setDone(id: String, done: Boolean) {
        tasks().document(id).update("done", done).await()
    }

    override suspend fun deleteTask(id: String) {
        tasks().document(id).delete().await()
    }

    override suspend fun importSampleTasks(): Int {
        val samples = api.getTasks()
        val batch = db.batch()
        samples.forEachIndexed { index, dto ->
            val dueDate = DueDates.daysFromToday(index + 1)
            batch.set(tasks().document(), dto.toDocument(dueDate))
        }
        batch.commit().await()
        return samples.size
    }

    private fun TaskDocument.toStudyTask() = StudyTask(
        id = id,
        title = title,
        subject = subject,
        deadline = deadline,
        description = description,
        priority = priority,
        done = done,
        dueDateMillis = dueDate?.toDate()?.time
    )

    private fun TaskDto.toDocument(dueDateMillis: Long) = TaskDocument(
        title = title ?: "Untitled task",
        subject = subject ?: "Other",
        dueDate = dueDateMillis.toTimestamp(),
        description = description ?: "",
        priority = priority ?: "Medium"
    )

    private fun Long.toTimestamp() = Timestamp(Date(this))
}
