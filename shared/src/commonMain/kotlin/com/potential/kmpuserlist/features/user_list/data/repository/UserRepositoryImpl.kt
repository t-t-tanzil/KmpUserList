package com.potential.kmpuserlist.features.user_list.data.repository

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.network.NetworkInfo
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.core.util.left
import com.potential.kmpuserlist.core.util.right
import com.potential.kmpuserlist.features.user_list.data.model.UserDto
import com.potential.kmpuserlist.features.user_list.data.source.UserLocalSource
import com.potential.kmpuserlist.features.user_list.data.source.UserRemoteSource
import com.potential.kmpuserlist.features.user_list.domain.entity.UserEntity
import com.potential.kmpuserlist.features.user_list.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Offline-first: every write lands in SQLDelight first. A sync is only ever a
 * best-effort follow-up - failures leave the row `isSynced = false` for the
 * connectivity listener / background worker to retry later.
 */
class UserRepositoryImpl(
    private val local: UserLocalSource,
    private val remote: UserRemoteSource,
    private val networkInfo: NetworkInfo
) : UserRepository {

    override fun observeUsers(): Flow<List<UserEntity>> =
        local.observeAll().map { rows ->
            rows.map { row ->
                UserEntity(
                    localId = row.localId,
                    remoteId = row.remoteId,
                    name = row.name,
                    age = row.age.toInt(),
                    isSynced = row.isSynced
                )
            }
        }

    override suspend fun addUser(name: String, age: Int): Either<Failure, Unit> {
        return try {
            val localId = local.insert(name, age)
            if (networkInfo.isConnected()) {
                trySyncOne(localId, name, age)
            }
            Unit.right()
        } catch (e: Exception) {
            Failure.CacheFailure(e.message ?: "Failed to save user locally").left()
        }
    }

    override suspend fun deleteUser(localId: Long): Either<Failure, Unit> {
        return try {
            local.delete(localId)
            Unit.right()
        } catch (e: Exception) {
            Failure.CacheFailure(e.message ?: "Failed to delete user").left()
        }
    }

    override suspend fun syncPendingUsers(): Either<Failure, Unit> {
        if (!networkInfo.isConnected()) return Unit.right()
        return try {
            local.selectPending().forEach { row ->
                trySyncOne(row.localId, row.name, row.age.toInt())
            }
            Unit.right()
        } catch (e: Exception) {
            Failure.ServerFailure(e.message ?: "Sync failed").left()
        }
    }

    private suspend fun trySyncOne(localId: Long, name: String, age: Int) {
        try {
            val created = remote.createUser(UserDto(name = name, age = age))
            local.markSynced(localId, created.id)
        } catch (e: Exception) {
            // Stays pending; the connectivity listener and periodic worker will retry.
        }
    }
}
