package com.example.studyflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sample_tasks")
data class SampleTaskEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val subject: String,
    val description: String,
    val priority: String,
    val dueInDays: Int
)
