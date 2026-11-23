package com.example.studyflow.di

import com.example.studyflow.data.repository.TaskRepositoryImpl
import com.example.studyflow.domain.repository.TaskRepository
import com.example.studyflow.notification.TimerNotifier
import com.example.studyflow.presentation.HomeViewModel
import com.example.studyflow.presentation.auth.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.example.studyflow.presentation.timer.TimerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<TaskRepository> { TaskRepositoryImpl(get()) }
    single { TimerNotifier(androidContext()) }
    viewModel { HomeViewModel(get()) }
    viewModel { TimerViewModel(get()) }
    single { FirebaseAuth.getInstance() }
    viewModel { AuthViewModel(get()) }
}
