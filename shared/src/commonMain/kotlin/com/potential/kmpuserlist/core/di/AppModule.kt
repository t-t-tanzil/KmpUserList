package com.potential.kmpuserlist.core.di

import app.cash.sqldelight.db.SqlDriver
import com.potential.kmpuserlist.core.database.AppDatabase
import com.potential.kmpuserlist.core.database.DatabaseDriverFactory
import com.potential.kmpuserlist.core.network.createHttpClient
import com.potential.kmpuserlist.core.network.platformHttpClientEngine
import com.potential.kmpuserlist.features.user_list.data.repository.UserRepositoryImpl
import com.potential.kmpuserlist.features.user_list.data.source.KtorUserRemoteSource
import com.potential.kmpuserlist.features.user_list.data.source.SqlDelightUserLocalSource
import com.potential.kmpuserlist.features.user_list.data.source.UserLocalSource
import com.potential.kmpuserlist.features.user_list.data.source.UserRemoteSource
import com.potential.kmpuserlist.features.user_list.domain.repository.UserRepository
import com.potential.kmpuserlist.features.user_list.domain.usecase.AddUserUseCase
import com.potential.kmpuserlist.features.user_list.domain.usecase.DeleteUserUseCase
import com.potential.kmpuserlist.features.user_list.domain.usecase.GetUsersUseCase
import com.potential.kmpuserlist.features.user_list.domain.usecase.SyncUsersUseCase
import com.potential.kmpuserlist.features.user_list.presentation.UserListViewModel
import org.koin.dsl.module

/** A mock API. Environment configuration lives here, where the app is wired together. */
private const val BASE_URL = "https://jsonplaceholder.typicode.com"

val coreModule = module {
    single { createHttpClient(platformHttpClientEngine()) }
    single<SqlDriver> { get<DatabaseDriverFactory>().createDriver() }
    single { AppDatabase(get()) }
}

val dataModule = module {
    single<UserLocalSource> { SqlDelightUserLocalSource(get()) }
    single<UserRemoteSource> { KtorUserRemoteSource(get(), BASE_URL) }
    single<UserRepository> { UserRepositoryImpl(get(), get(), get()) }
}

val domainModule = module {
    factory { GetUsersUseCase(get()) }
    factory { AddUserUseCase(get()) }
    factory { DeleteUserUseCase(get()) }
    factory { SyncUsersUseCase(get()) }
}

// single = one shared instance; factory = a new one each time it is asked for.
val presentationModule = module {
    factory { UserListViewModel(get(), get(), get(), get(), get()) }
}

fun sharedModules() = listOf(coreModule, dataModule, domainModule, presentationModule)
