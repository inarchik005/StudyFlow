package com.example.studyflow.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SampleTaskDao {

    @Query("SELECT * FROM sample_tasks ORDER BY dueInDays")
    abstract fun observeAll(): Flow<List<SampleTaskEntity>>

    @Upsert
    abstract suspend fun upsertAll(items: List<SampleTaskEntity>)

    @Query("DELETE FROM sample_tasks")
    abstract suspend fun clear()

    @Transaction
    open suspend fun replaceAll(items: List<SampleTaskEntity>) {
        clear()
        upsertAll(items)
    }
}
