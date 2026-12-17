package com.example.studyflow.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class TaskDocument(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val deadline: String = "",
    val dueDate: Timestamp? = null,
    val description: String = "",
    val priority: String = "Medium",
    val done: Boolean = false,
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)
