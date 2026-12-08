package com.example.studyflow.di

import com.example.studyflow.data.analytics.FirebaseAnalyticsTracker
import com.example.studyflow.data.repository.AuthRepositoryImpl
import com.example.studyflow.data.repository.TaskRepositoryImpl
import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.example.studyflow.domain.repository.AuthRepository
import com.example.studyflow.domain.repository.TaskRepository
import com.example.studyflow.notification.TimerNotifier
import com.example.studyflow.presentation.HomeViewModel
import com.example.studyflow.presentation.auth.LoginViewModel
import com.example.studyflow.presentation.timer.TimerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<TaskRepository> { TaskRepositoryImpl(get(), get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(get()) }
    single { TimerNotifier(androidContext()) }
    viewModel { HomeViewModel(get(), get()) }
    viewModel { TimerViewModel(get()) }
    viewModel { LoginViewModel(get()) }
}
