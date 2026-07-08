package com.potential.kmpuserlist.features.user_list.domain.usecase

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.usecase.UseCase
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.features.user_list.domain.repository.UserRepository

class DeleteUserUseCase(
    private val repository: UserRepository
) : UseCase<Either<Failure, Unit>, Long> {
    override suspend fun invoke(params: Long): Either<Failure, Unit> =
        repository.deleteUser(params)
}
