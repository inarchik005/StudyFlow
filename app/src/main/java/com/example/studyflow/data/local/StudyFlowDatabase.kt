package com.example.studyflow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SampleTaskEntity::class], version = 1, exportSchema = false)
abstract class StudyFlowDatabase : RoomDatabase() {
    abstract fun sampleTaskDao(): SampleTaskDao
}
