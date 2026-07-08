package com.potential.kmpuserlist.features.user_list.data.source

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.potential.kmpuserlist.core.database.AppDatabase
import com.potential.kmpuserlist.core.database.UserEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

class UserLocalSource(database: AppDatabase) {
    private val queries = database.userQueries

    fun observeAll(): Flow<List<UserEntry>> =
        queries.selectAll().asFlow().mapToList(Dispatchers.Default)

    fun selectPending(): List<UserEntry> =
        queries.selectPending().executeAsList()

    fun insert(name: String, age: Int): Long {
        queries.insertUser(remoteId = null, name = name, age = age.toLong(), isSynced = false)
        return queries.lastInsertRowId().executeAsOne()
    }

    fun markSynced(localId: Long, remoteId: Long?) {
        queries.markSynced(remoteId, localId)
    }

    fun delete(localId: Long) {
        queries.deleteUser(localId)
    }
}
