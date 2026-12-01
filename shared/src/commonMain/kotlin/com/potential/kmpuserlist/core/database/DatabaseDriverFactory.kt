package com.potential.kmpuserlist.core.database

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.potential.kmpuserlist.core.platform.PlatformContext

/**
 * Opens the app's SQLite file on each platform. It takes the schema as a parameter, so
 * core does not need to know which tables the features define.
 */
expect class DatabaseDriverFactory(context: PlatformContext) {
    fun createDriver(schema: SqlSchema<QueryResult.Value<Unit>>): SqlDriver
}
