package com.potential.kmpuserlist.features.user_list.fakes

import com.potential.kmpuserlist.core.database.UserEntry
import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.network.NetworkInfo
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.core.util.right
import com.potential.kmpuserlist.features.user_list.data.model.UserDto
import com.potential.kmpuserlist.features.user_list.data.source.UserLocalSource
import com.potential.kmpuserlist.features.user_list.data.source.UserRemoteSource
import com.potential.kmpuserlist.features.user_list.domain.entity.SyncResult
import com.potential.kmpuserlist.features.user_list.domain.entity.UserEntity
import com.potential.kmpuserlist.features.user_list.domain.repository.UserRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

// Hand-written fakes: each is a small, working stand-in. No mocking library needed.

/** Remembers what the use case passed on. */
class FakeUserRepository : UserRepository {
    val added = mutableListOf<Pair<String, Int>>()

    override suspend fun addUser(name: String, age: Int): Either<Failure, Unit> {
        added += name to age
        return Unit.right()
    }

    override fun observeUsers(): Flow<List<UserEntity>> = flowOf(emptyList())
    override suspend fun deleteUser(localId: Long): Either<Failure, Unit> = Unit.right()
    override suspend fun syncPendingUsers(): Either<Failure, SyncResult> = SyncResult(0, 0).right()
}

/** A list instead of a database. */
class FakeUserLocalSource : UserLocalSource {
    private val table = MutableStateFlow(emptyList<UserEntry>())
    val rows: List<UserEntry> get() = table.value
    private var lastId = 0L

    override fun observeAll(): Flow<List<UserEntry>> = table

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

class FakeNetworkInfo(var online: Boolean = true) : NetworkInfo {
    override fun isConnected(): Boolean = online
    override fun observe(): Flow<Boolean> = flowOf(online)
}
