package com.potential.kmpuserlist.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.potential.kmpuserlist.core.platform.PlatformContext
import java.io.File

actual class DatabaseDriverFactory actual constructor(context: PlatformContext) {
    actual fun createDriver(): SqlDriver {
        val dbFile = File(System.getProperty("user.home"), ".kmpuserlist/user_list.db")
        dbFile.parentFile.mkdirs()
        // Unlike the Android and iOS drivers, the JDBC driver does not create tables itself.
        val alreadyExists = dbFile.exists()
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
        if (!alreadyExists) {
            AppDatabase.Schema.create(driver)
        }
        return driver
    }
}
