package com.example.studyflow.di

import com.example.studyflow.data.analytics.FirebaseAnalyticsTracker
import com.example.studyflow.data.repository.AuthRepositoryImpl
import com.example.studyflow.data.repository.SampleTaskRepositoryImpl
import com.example.studyflow.data.repository.SettingsRepositoryImpl
import com.example.studyflow.data.repository.TaskRepositoryImpl
import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.example.studyflow.domain.repository.AuthRepository
import com.example.studyflow.domain.repository.SampleTaskRepository
import com.example.studyflow.domain.repository.SettingsRepository
import com.example.studyflow.domain.repository.TaskRepository
import com.example.studyflow.domain.usecase.AddTaskUseCase
import com.example.studyflow.domain.usecase.DeleteTaskUseCase
import com.example.studyflow.domain.usecase.ObserveTaskStatsUseCase
import com.example.studyflow.domain.usecase.ObserveTasksUseCase
import com.example.studyflow.domain.usecase.ToggleFavoriteUseCase
import com.example.studyflow.domain.usecase.ToggleTaskDoneUseCase
import com.example.studyflow.domain.usecase.UpdateTaskUseCase
import com.example.studyflow.notification.TimerNotifier
import com.example.studyflow.presentation.AppViewModel
import com.example.studyflow.presentation.auth.LoginViewModel
import com.example.studyflow.presentation.detail.TaskDetailViewModel
import com.example.studyflow.presentation.library.LibraryViewModel
import com.example.studyflow.presentation.profile.ProfileViewModel
import com.example.studyflow.presentation.tasks.TasksViewModel
import com.example.studyflow.presentation.timer.TimerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<TaskRepository> { TaskRepositoryImpl(get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    single<SampleTaskRepository> { SampleTaskRepositoryImpl(get(), get(), get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(get()) }
    single { TimerNotifier(androidContext()) }

    factory { ObserveTasksUseCase(get()) }
    factory { ObserveTaskStatsUseCase(get()) }
    factory { AddTaskUseCase(get(), get()) }
    factory { UpdateTaskUseCase(get()) }
    factory { ToggleTaskDoneUseCase(get(), get()) }
    factory { ToggleFavoriteUseCase(get()) }
    factory { DeleteTaskUseCase(get()) }

    viewModel { AppViewModel(get(), get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { TasksViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { TaskDetailViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { TimerViewModel(get(), get()) }
    viewModel { ProfileViewModel(get(), get(), get(), get()) }
    viewModel { LibraryViewModel(get(), get(), get()) }
}
