package com.onestep.interviewapp.di

import androidx.room.Room
import com.onestep.interviewapp.data.local.AppDatabase
import com.onestep.interviewapp.util.Constants
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {

    // Room Database (Singleton)
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            Constants.DATABASE_NAME
        ).build()
    }

    // DAOs (Singleton)
    single { get<AppDatabase>().repositoryDao() }
    single { get<AppDatabase>().starredRepositoryDao() }
}
