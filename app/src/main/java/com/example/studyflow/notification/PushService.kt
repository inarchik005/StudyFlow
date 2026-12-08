package com.example.studyflow.notification

import android.util.Log
import com.example.studyflow.domain.repository.AuthRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import org.koin.android.ext.android.inject

class PushService : FirebaseMessagingService() {

    private val authRepository: AuthRepository by inject()
    private val notifier: TimerNotifier by inject()

    override fun onNewToken(token: String) {
        Log.d("FCM", "New token: $token")
        authRepository.saveFcmToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: return
        val body = message.notification?.body ?: message.data["body"].orEmpty()
        notifier.showMessage(title, body)
    }
}
