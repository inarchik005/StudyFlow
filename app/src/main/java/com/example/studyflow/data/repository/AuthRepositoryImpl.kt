package com.example.studyflow.data.repository

import android.util.Log
import com.example.studyflow.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val messaging: FirebaseMessaging
) : AuthRepository {

    private val name = MutableStateFlow(auth.currentUser?.displayName)

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override val currentUserEmail: String?
        get() = auth.currentUser?.email

    override val userName: Flow<String?> = name.asStateFlow()

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
        name.value = auth.currentUser?.displayName
        saveCurrentToken()
    }

    override suspend fun signUp(name: String, email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
        if (name.isNotBlank()) updateName(name)
        saveCurrentToken()
    }

    override suspend fun updateName(name: String) {
        val user = auth.currentUser ?: return
        val request = UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
        user.updateProfile(request).await()
        this.name.value = name.trim()
    }

    override fun signOut() {
        auth.signOut()
        name.value = null
    }

    override fun saveFcmToken(token: String) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge())
    }

    private suspend fun saveCurrentToken() {
        try {
            val token = messaging.token.await()
            Log.d("FCM", "Token: $token")
            saveFcmToken(token)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("FCM", "Could not save the FCM token", e)
        }
    }
}
