package com.potential.kmpuserlist.core.di

import com.potential.kmpuserlist.core.network.createHttpClient
import com.potential.kmpuserlist.core.network.platformHttpClientEngine
import org.koin.dsl.module

/** Tools any feature can use. Nothing in `core` knows which features exist. */
val coreModule = module {
    single { createHttpClient(platformHttpClientEngine()) }
}
