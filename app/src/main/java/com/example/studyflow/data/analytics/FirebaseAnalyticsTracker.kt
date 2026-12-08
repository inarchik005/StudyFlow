package com.example.studyflow.data.analytics

import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent

class FirebaseAnalyticsTracker(
    private val analytics: FirebaseAnalytics
) : AnalyticsTracker {

    override fun logScreenView(screenName: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        }
    }

    override fun logTaskCreated(subject: String) {
        analytics.logEvent("task_created") {
            param("subject", subject)
        }
    }

    override fun logTaskCompleted(priority: String) {
        analytics.logEvent("task_completed") {
            param("priority", priority)
        }
    }
}
