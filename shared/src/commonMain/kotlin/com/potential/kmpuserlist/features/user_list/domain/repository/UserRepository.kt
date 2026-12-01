package com.potential.kmpuserlist.features.user_list.domain.repository

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.features.user_list.domain.entity.SyncResult
import com.potential.kmpuserlist.features.user_list.domain.entity.UserEntity
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun observeUsers(): Flow<List<UserEntity>>
    suspend fun addUser(name: String, age: Int): Either<Failure, Unit>
    suspend fun deleteUser(localId: Long): Either<Failure, Unit>

    /** Left only if local storage fails; rows the server did not accept are counted in the result. */
    suspend fun syncPendingUsers(): Either<Failure, SyncResult>
}
