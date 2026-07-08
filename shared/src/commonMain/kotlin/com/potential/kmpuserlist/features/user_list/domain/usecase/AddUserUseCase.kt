package com.potential.kmpuserlist.features.user_list.domain.usecase

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.usecase.UseCase
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.features.user_list.domain.repository.UserRepository

data class AddUserParams(val name: String, val age: Int)

class AddUserUseCase(
    private val repository: UserRepository
) : UseCase<Either<Failure, Unit>, AddUserParams> {
    override suspend fun invoke(params: AddUserParams): Either<Failure, Unit> =
        repository.addUser(params.name, params.age)
}
