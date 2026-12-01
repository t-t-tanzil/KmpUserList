package com.potential.kmpuserlist.features.user_list.domain.usecase

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.usecase.UseCase
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.features.user_list.domain.entity.SyncResult
import com.potential.kmpuserlist.features.user_list.domain.repository.UserRepository

class SyncUsersUseCase(
    private val repository: UserRepository
) : UseCase<Either<Failure, SyncResult>, Unit> {
    override suspend fun invoke(params: Unit): Either<Failure, SyncResult> =
        repository.syncPendingUsers()
}
