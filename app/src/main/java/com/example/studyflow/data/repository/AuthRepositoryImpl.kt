package com.example.studyflow.data.repository

import android.util.Log
import com.example.studyflow.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val messaging: FirebaseMessaging
) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
        saveCurrentToken()
    }

    override suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
        saveCurrentToken()
    }

    override fun signOut() {
        auth.signOut()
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
