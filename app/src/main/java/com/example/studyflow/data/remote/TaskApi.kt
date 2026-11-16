package com.example.studyflow.data.remote

import retrofit2.http.GET

interface TaskApi {
    @GET("api/tasks.json")
    suspend fun getTasks(): List<TaskDto>
}
