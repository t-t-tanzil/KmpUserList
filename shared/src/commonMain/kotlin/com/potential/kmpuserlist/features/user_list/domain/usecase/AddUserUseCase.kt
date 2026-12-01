package com.potential.kmpuserlist.features.user_list.domain.usecase

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.error.Failure.ValidationFailure
import com.potential.kmpuserlist.core.usecase.UseCase
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.core.util.left
import com.potential.kmpuserlist.features.user_list.domain.repository.UserRepository

data class AddUserParams(val name: String, val age: Int)

/**
 * The only place that knows what a valid user is, so every screen on every platform
 * gets the same rules.
 */
class AddUserUseCase(
    private val repository: UserRepository
) : UseCase<Either<Failure, Unit>, AddUserParams> {

    override suspend fun invoke(params: AddUserParams): Either<Failure, Unit> {
        val name = params.name.trim()
        return when {
            name.isEmpty() -> ValidationFailure("Name cannot be empty").left()
            // "No digits" rather than "letters only": O'Brien, Anne-Marie and Bangla
            // vowel signs are all valid in a name but are not letters.
            name.any { it.isDigit() } -> ValidationFailure("Name cannot contain numbers").left()
            params.age !in VALID_AGES -> ValidationFailure("Enter a valid age (1–150)").left()
            else -> repository.addUser(name, params.age)
        }
    }

    private companion object {
        val VALID_AGES = 1..150
    }
}
