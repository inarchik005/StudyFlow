package com.example.studyflow.domain.model

data class SampleTask(
    val id: Int,
    val title: String,
    val subject: String,
    val description: String,
    val priority: String,
    val dueInDays: Int
)
