package com.potential.kmpuserlist.core.database

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.potential.kmpuserlist.core.platform.PlatformContext

actual class DatabaseDriverFactory actual constructor(private val context: PlatformContext) {
    actual fun createDriver(schema: SqlSchema<QueryResult.Value<Unit>>): SqlDriver =
        AndroidSqliteDriver(schema, context, "user_list.db")
}
