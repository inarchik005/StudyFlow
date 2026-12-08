package com.example.studyflow.domain.model

data class StudyTask(
    val id: String,
    val title: String,
    val subject: String,
    val deadline: String,
    val description: String,
    val priority: String,
    val done: Boolean = false
)
