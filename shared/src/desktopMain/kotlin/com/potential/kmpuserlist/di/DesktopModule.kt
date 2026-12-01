package com.potential.kmpuserlist.di

import com.potential.kmpuserlist.core.database.DatabaseDriverFactory
import com.potential.kmpuserlist.core.network.DesktopNetworkInfo
import com.potential.kmpuserlist.core.network.NetworkInfo
import com.potential.kmpuserlist.core.platform.PlatformContext
import com.potential.kmpuserlist.features.user_list.sync.PeriodicSyncScheduler
import com.potential.kmpuserlist.features.user_list.sync.SyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

private object DesktopPlatformContext : PlatformContext()

fun desktopPlatformModule() = module {
    single { DatabaseDriverFactory(DesktopPlatformContext) }
    single<NetworkInfo> { DesktopNetworkInfo() }
    // The JVM has no WorkManager: a loop that lives as long as the app does.
    single<SyncScheduler> {
        PeriodicSyncScheduler(get(), CoroutineScope(SupervisorJob() + Dispatchers.Default))
    }
}
