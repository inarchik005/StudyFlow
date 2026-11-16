package com.example.studyflow.data.remote

import com.google.gson.annotations.SerializedName

data class TaskDto(
    val id: Int,
    val title: String?,
    val subject: String?,
    @SerializedName("due_date") val dueDate: String?,
    val description: String?,
    val priority: String?
)
