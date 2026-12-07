package com.example.teammaravillaapp

import android.app.Application
import com.example.teammaravillaapp.data.sync.SyncWorkerFactory
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TeamMaravillaApp : Application(), androidx.work.Configuration.Provider {
    @javax.inject.Inject lateinit var syncWorkerFactory: SyncWorkerFactory
    override val workManagerConfiguration: androidx.work.Configuration
        get() = androidx.work.Configuration.Builder().setWorkerFactory(syncWorkerFactory).build()
}
