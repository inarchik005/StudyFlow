package com.example.studyflow

import android.app.Application
import com.example.studyflow.di.appModule
import com.example.studyflow.di.firebaseModule
import com.example.studyflow.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class StudyFlowApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@StudyFlowApplication)
            modules(networkModule, firebaseModule, appModule)
        }
    }
}
