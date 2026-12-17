package com.example.studyflow.data.repository

import com.example.studyflow.data.remote.TaskDocument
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

    override suspend fun addTask(
        title: String,
        subject: String,
        dueDateMillis: Long?,
        description: String,
        priority: String
    ) {
        val document = TaskDocument(
            title = title,
            subject = subject,
            dueDate = dueDateMillis?.toTimestamp(),
            description = description,
            priority = priority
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

    override suspend fun setFavorite(id: String, favorite: Boolean) {
        tasks().document(id).update("favorite", favorite).await()
    }

    override suspend fun deleteTask(id: String) {
        tasks().document(id).delete().await()
    }

    private fun TaskDocument.toStudyTask() = StudyTask(
        id = id,
        title = title,
        subject = subject,
        deadline = deadline,
        description = description,
        priority = priority,
        done = done,
        favorite = favorite,
        dueDateMillis = dueDate?.toDate()?.time
    )

    private fun Long.toTimestamp() = Timestamp(Date(this))
}
