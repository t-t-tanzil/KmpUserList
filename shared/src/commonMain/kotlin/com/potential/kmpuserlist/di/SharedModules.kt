package com.potential.kmpuserlist.di

import app.cash.sqldelight.db.SqlDriver
import com.potential.kmpuserlist.core.database.DatabaseDriverFactory
import com.potential.kmpuserlist.core.di.coreModule
import com.potential.kmpuserlist.database.AppDatabase
import com.potential.kmpuserlist.features.user_list.di.userListModule
import org.koin.dsl.module

/**
 * The composition root: the one place that knows every part of the app and plugs them
 * together. `core` and the features never import anything from here.
 */

/** A mock API. Environment configuration lives here, where the app is wired together. */
private const val BASE_URL = "https://jsonplaceholder.typicode.com"

// AppDatabase is generated from the .sq files of every feature, so it belongs to the app,
// not to core. Each feature only receives its own queries.
private val databaseModule = module {
    single<SqlDriver> { get<DatabaseDriverFactory>().createDriver(AppDatabase.Schema) }
    single { AppDatabase(get()) }
    single { get<AppDatabase>().userQueries }
}

fun sharedModules() = listOf(coreModule, databaseModule, userListModule(BASE_URL))
