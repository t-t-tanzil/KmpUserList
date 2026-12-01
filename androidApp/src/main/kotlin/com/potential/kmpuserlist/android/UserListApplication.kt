package com.potential.kmpuserlist.android

import android.app.Application
import com.potential.kmpuserlist.di.androidPlatformModule
import com.potential.kmpuserlist.di.sharedModules
import com.potential.kmpuserlist.features.user_list.sync.SyncScheduler
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class UserListApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@UserListApplication)
            modules(sharedModules() + androidPlatformModule() + androidAppModule)
        }

        // Scheduled here, not from a screen, so it does not depend on any UI being opened.
        get<SyncScheduler>().schedulePeriodic()
    }
}
