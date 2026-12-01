package com.potential.kmpuserlist.di

import com.potential.kmpuserlist.core.database.DatabaseDriverFactory
import com.potential.kmpuserlist.core.network.AndroidNetworkInfo
import com.potential.kmpuserlist.core.network.NetworkInfo
import com.potential.kmpuserlist.features.user_list.sync.SyncScheduler
import com.potential.kmpuserlist.features.user_list.sync.WorkManagerSyncScheduler
import org.koin.dsl.module

/**
 * The Android parts that need a Context. Register this alongside [sharedModules] when
 * calling `startKoin { androidContext(app) }`.
 */
fun androidPlatformModule() = module {
    single { DatabaseDriverFactory(get()) }
    single<NetworkInfo> { AndroidNetworkInfo(get()) }
    single<SyncScheduler> { WorkManagerSyncScheduler(get()) }
}
