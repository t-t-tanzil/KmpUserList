package com.potential.kmpuserlist.features.user_list.data.source

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.potential.kmpuserlist.database.AppDatabase

/** The real queries against a real SQLite database that lives in memory. */
class SqlDelightUserLocalSourceTest : UserLocalSourceContract() {
    override fun createSource(): UserLocalSource {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        AppDatabase.Schema.create(driver)
        return SqlDelightUserLocalSource(AppDatabase(driver).userQueries)
    }
}
