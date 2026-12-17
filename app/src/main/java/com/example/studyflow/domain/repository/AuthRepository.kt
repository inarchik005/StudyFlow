package com.example.studyflow.domain.repository

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUserId: String?
    val currentUserEmail: String?
    val userName: Flow<String?>
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(name: String, email: String, password: String)
    suspend fun updateName(name: String)
    fun signOut()
    fun saveFcmToken(token: String)
}
