package com.potential.kmpuserlist.features.user_list.di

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

/**
 * Everything the user list feature builds. The app passes in what depends on the
 * environment (the server address) and provides the platform parts.
 *
 * single = one shared instance; factory = a new one each time it is asked for.
 */
fun userListModule(baseUrl: String) = module {
    // data
    single<UserLocalSource> { SqlDelightUserLocalSource(get()) }
    single<UserRemoteSource> { KtorUserRemoteSource(get(), baseUrl) }
    single<UserRepository> { UserRepositoryImpl(get(), get(), get()) }

    // domain
    factory { GetUsersUseCase(get()) }
    factory { AddUserUseCase(get()) }
    factory { DeleteUserUseCase(get()) }
    factory { SyncUsersUseCase(get()) }

    // presentation
    factory { UserListViewModel(get(), get(), get(), get(), get()) }
}
