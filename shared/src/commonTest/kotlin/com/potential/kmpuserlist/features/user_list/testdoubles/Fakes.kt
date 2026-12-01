package com.potential.kmpuserlist.features.user_list.testdoubles

import com.potential.kmpuserlist.core.network.NetworkInfo
import com.potential.kmpuserlist.features.user_list.data.model.UserDto
import com.potential.kmpuserlist.features.user_list.data.source.UserLocalSource
import com.potential.kmpuserlist.features.user_list.data.source.UserRemoteSource
import com.potential.kmpuserlist.features.userlist.data.local.UserEntry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

// Fakes: small working implementations. A test acts on them and then checks the state
// they end up in. UserLocalSourceContract proves FakeUserLocalSource behaves like the
// real database.

/** A list instead of a database. */
class FakeUserLocalSource : UserLocalSource {
    private val table = MutableStateFlow(emptyList<UserEntry>())
    val rows: List<UserEntry> get() = table.value
    private var lastId = 0L

    // Newest first, like the real query.
    override fun observeAll(): Flow<List<UserEntry>> =
        table.map { rows -> rows.sortedByDescending { it.localId } }

    override fun selectPending(): List<UserEntry> = rows.filter { !it.isSynced }

    override fun insert(name: String, age: Int): Long {
        val id = ++lastId
        table.value = rows + UserEntry(id, null, name, age.toLong(), false)
        return id
    }

    override fun markSynced(localId: Long, remoteId: Long?) {
        table.value = rows.map {
            if (it.localId == localId) it.copy(remoteId = remoteId, isSynced = true) else it
        }
    }

    override fun delete(localId: Long) {
        table.value = rows.filterNot { it.localId == localId }
    }
}

/** A server that succeeds unless told to fail. */
class FakeUserRemoteSource : UserRemoteSource {
    /** How many of the next calls should throw. */
    var failuresLeft = 0
    var error: Throwable = RuntimeException("server unavailable")
    val received = mutableListOf<UserDto>()
    /** Makes a request take a while, so that calls can overlap. */
    var responseTimeMillis = 0L

    override suspend fun createUser(dto: UserDto): UserDto {
        received += dto
        delay(responseTimeMillis)
        if (failuresLeft > 0) {
            failuresLeft--
            throw error
        }
        return dto.copy(id = 100L + received.size)
    }
}

/** Set [online] to simulate losing or getting back the connection. */
class FakeNetworkInfo(online: Boolean = true) : NetworkInfo {
    private val state = MutableStateFlow(online)

    var online: Boolean
        get() = state.value
        set(value) {
            state.value = value
        }

    override fun isConnected(): Boolean = state.value
    override fun observe(): Flow<Boolean> = state
}
