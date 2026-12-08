package com.example.studyflow.domain.analytics

interface AnalyticsTracker {
    fun logScreenView(screenName: String)
    fun logTaskCreated(subject: String)
    fun logTaskCompleted(priority: String)
}
