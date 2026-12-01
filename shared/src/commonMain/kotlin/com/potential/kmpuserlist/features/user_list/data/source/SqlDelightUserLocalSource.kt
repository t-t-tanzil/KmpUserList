package com.potential.kmpuserlist.features.user_list.data.source

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.potential.kmpuserlist.features.userlist.data.local.UserEntry
import com.potential.kmpuserlist.features.userlist.data.local.UserQueries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

/** Gets only this feature's queries (generated from data/local/User.sq), not the whole database. */
class SqlDelightUserLocalSource(private val queries: UserQueries) : UserLocalSource {

    // Emits again after every write. The query runs off the main thread.
    override fun observeAll(): Flow<List<UserEntry>> =
        queries.selectAll().asFlow().mapToList(Dispatchers.Default)

    override fun selectPending(): List<UserEntry> =
        queries.selectPending().executeAsList()

    // One transaction, so another insert can't slip in before we read the new id.
    override fun insert(name: String, age: Int): Long =
        queries.transactionWithResult {
            queries.insertUser(remoteId = null, name = name, age = age.toLong(), isSynced = false)
            queries.lastInsertRowId().executeAsOne()
        }

    override fun markSynced(localId: Long, remoteId: Long?) {
        queries.markSynced(remoteId, localId)
    }

    override fun delete(localId: Long) {
        queries.deleteUser(localId)
    }
}
