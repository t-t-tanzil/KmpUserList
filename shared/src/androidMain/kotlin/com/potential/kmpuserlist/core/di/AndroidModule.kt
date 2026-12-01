package com.potential.kmpuserlist.core.di

import com.potential.kmpuserlist.core.database.DatabaseDriverFactory
import com.potential.kmpuserlist.core.network.AndroidNetworkInfo
import com.potential.kmpuserlist.core.network.NetworkInfo
import com.potential.kmpuserlist.core.worker.SyncScheduler
import org.koin.dsl.module

/**
 * Provides the Android actuals that need a Context. Register this alongside
 * [sharedModules] when calling `startKoin { androidContext(app) }`.
 */
fun androidPlatformModule() = module {
    single { DatabaseDriverFactory(get()) }
    single<NetworkInfo> { AndroidNetworkInfo(get()) }
    single { SyncScheduler(get()) }
}
