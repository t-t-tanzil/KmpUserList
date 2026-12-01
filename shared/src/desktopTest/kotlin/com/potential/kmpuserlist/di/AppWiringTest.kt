package com.potential.kmpuserlist.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.potential.kmpuserlist.core.network.NetworkInfo
import com.potential.kmpuserlist.database.AppDatabase
import com.potential.kmpuserlist.features.user_list.presentation.UserListViewModel
import com.potential.kmpuserlist.features.user_list.sync.SyncScheduler
import com.potential.kmpuserlist.features.user_list.testdoubles.FakeNetworkInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Koin finds a missing or wrong definition only when something asks for it, at run time.
 * This builds what the app asks for at startup with the real modules, so wiring mistakes
 * fail here instead.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AppWiringTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `the desktop app can build everything it asks for`() {
        // Replaces only what would touch the outside world: the database file and the network.
        val outsideWorld = module {
            single<SqlDriver> {
                JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { AppDatabase.Schema.create(it) }
            }
            single<NetworkInfo> { FakeNetworkInfo(online = false) }
        }
        val koin = koinApplication {
            modules(sharedModules() + desktopPlatformModule() + outsideWorld)
        }.koin

        try {
            koin.get<SyncScheduler>()
            koin.get<UserListViewModel>().onCleared()
        } finally {
            koin.close()
        }
    }
}
