package com.dev.gymnestic

import android.app.Application
import com.dev.gymnestic.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class GymnesticApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@GymnesticApp)
            modules(appModules)
        }
    }
}
