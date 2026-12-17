package com.example.studyflow.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.example.studyflow.data.local.StudyFlowDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val storageModule = module {
    single<CoroutineDispatcher> { Dispatchers.IO }
    single {
        Room.databaseBuilder(androidContext(), StudyFlowDatabase::class.java, "studyflow.db").build()
    }
    single { get<StudyFlowDatabase>().sampleTaskDao() }
    single {
        PreferenceDataStoreFactory.create {
            androidContext().preferencesDataStoreFile("settings")
        }
    }
}
