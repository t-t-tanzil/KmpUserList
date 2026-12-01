package com.potential.kmpuserlist.features.user_list.data.source

import com.potential.kmpuserlist.features.userlist.data.local.UserEntry
import kotlinx.coroutines.flow.Flow

/**
 * What the repository needs from local storage. It is an interface so tests can pass
 * an in-memory fake instead of a real database.
 *
 * It returns the SQLDelight row type on purpose: this contract lives in the data layer.
 */
interface UserLocalSource {
    fun observeAll(): Flow<List<UserEntry>>
    fun selectPending(): List<UserEntry>

    /** Saves a new, not-yet-synced row and returns its local id. */
    fun insert(name: String, age: Int): Long
    fun markSynced(localId: Long, remoteId: Long?)
    fun delete(localId: Long)
}
