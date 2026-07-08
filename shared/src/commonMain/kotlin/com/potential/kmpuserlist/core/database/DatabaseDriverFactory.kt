package com.potential.kmpuserlist.core.database

import app.cash.sqldelight.db.SqlDriver
import com.potential.kmpuserlist.core.platform.PlatformContext

expect class DatabaseDriverFactory(context: PlatformContext) {
    fun createDriver(): SqlDriver
}
