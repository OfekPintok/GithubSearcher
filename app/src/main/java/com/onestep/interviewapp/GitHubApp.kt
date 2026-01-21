package com.onestep.interviewapp

import android.app.Application
import android.util.Log
import com.onestep.interviewapp.di.appModule
import com.onestep.interviewapp.di.networkModule
import com.onestep.interviewapp.di.repositoryModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class GitHubApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@GitHubApp)
            modules(
                networkModule,
                appModule,
                repositoryModule
            )
        }
    }
}
