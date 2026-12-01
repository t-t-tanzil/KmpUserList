package com.potential.kmpuserlist.core.di

import com.potential.kmpuserlist.core.database.DatabaseDriverFactory
import com.potential.kmpuserlist.core.network.DesktopNetworkInfo
import com.potential.kmpuserlist.core.network.NetworkInfo
import com.potential.kmpuserlist.core.platform.PlatformContext
import com.potential.kmpuserlist.core.worker.SyncScheduler
import org.koin.dsl.module

private object DesktopPlatformContext : PlatformContext()

fun desktopPlatformModule() = module {
    single { DatabaseDriverFactory(DesktopPlatformContext) }
    single<NetworkInfo> { DesktopNetworkInfo() }
    single { SyncScheduler(DesktopPlatformContext) }
}
