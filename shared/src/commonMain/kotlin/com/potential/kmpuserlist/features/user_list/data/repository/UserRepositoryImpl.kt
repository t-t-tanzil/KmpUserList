package com.potential.kmpuserlist.features.user_list.data.repository

import com.potential.kmpuserlist.features.userlist.data.local.UserEntry
import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.network.NetworkInfo
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.core.util.left
import com.potential.kmpuserlist.core.util.right
import com.potential.kmpuserlist.features.user_list.data.mapper.toDomain
import com.potential.kmpuserlist.features.user_list.data.model.UserDto
import com.potential.kmpuserlist.features.user_list.data.source.UserLocalSource
import com.potential.kmpuserlist.features.user_list.data.source.UserRemoteSource
import com.potential.kmpuserlist.features.user_list.domain.entity.SyncResult
import com.potential.kmpuserlist.features.user_list.domain.entity.UserEntity
import com.potential.kmpuserlist.features.user_list.domain.repository.UserRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.InternalSerializationApi
import kotlin.coroutines.cancellation.CancellationException

/**
 * Offline-first: every write lands in SQLDelight first. A sync is only ever a
 * best-effort follow-up - failures leave the row `isSynced = false` for the
 * connectivity listener / background worker to retry later.
 */
class UserRepositoryImpl(
    private val local: UserLocalSource,
    private val remote: UserRemoteSource,
    private val networkInfo: NetworkInfo,
    // Database calls and the connectivity check block their thread, and callers are on
    // the main thread, so every suspend function here switches away first.
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : UserRepository {

    // One sender at a time. The reconnect sync, the background worker and an add can
    // overlap, and without this each of them would POST the same pending row.
    // Koin creates one repository per app process, so they all share this lock.
    private val sendLock = Mutex()

    override fun observeUsers(): Flow<List<UserEntity>> =
        local.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun addUser(name: String, age: Int): Either<Failure, Unit> = withContext(dispatcher) {
        try {
            val localId = local.insert(name, age)
            if (networkInfo.isConnected()) {
                sendLock.withLock {
                    // A sync may have sent this row while we waited for the lock.
                    local.selectPending()
                        .firstOrNull { it.localId == localId }
                        ?.let { trySend(it) }
                }
            }
            Unit.right()
        } catch (e: Exception) {
            if (e is CancellationException) throw e // cancelled, not failed
            Failure.CacheFailure(e.message ?: "Failed to save user locally").left()
        }
    }

    // Local only. Deleting on the server too would need to remember deletions made offline.
    override suspend fun deleteUser(localId: Long): Either<Failure, Unit> = withContext(dispatcher) {
        try {
            local.delete(localId)
            Unit.right()
        } catch (e: Exception) {
            if (e is CancellationException) throw e // cancelled, not failed
            Failure.CacheFailure(e.message ?: "Failed to delete user").left()
        }
    }

    override suspend fun syncPendingUsers(): Either<Failure, SyncResult> = withContext(dispatcher) {
        try {
            sendLock.withLock {
                val pending = local.selectPending()
                val synced = if (networkInfo.isConnected()) {
                    pending.count { trySend(it) } // one request per row, in order
                } else {
                    0 // offline: make no network calls, everything stays pending
                }
                SyncResult(synced = synced, stillPending = pending.size - synced).right()
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e // cancelled, not failed
            Failure.CacheFailure(e.message ?: "Failed to read pending users").left()
        }
    }

    /** Returns false if the row could not be sent. It then stays pending. */
    @OptIn(InternalSerializationApi::class)
    private suspend fun trySend(row: UserEntry): Boolean {
        return try {
            val created = remote.createUser(UserDto(name = row.name, age = row.age.toInt()))
            local.markSynced(row.localId, created.id)
            true
        } catch (e: Exception) {
            if (e is CancellationException) throw e // cancelled, not failed
            false
        }
    }
}
