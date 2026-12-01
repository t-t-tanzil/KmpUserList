package com.potential.kmpuserlist.core.usecase

/**
 * A shared shape for "do one thing" use cases, so they are all called the same way.
 * It is a team convention; nothing depends on it polymorphically. GetUsersUseCase
 * returns a stream rather than suspending, so it does not implement it.
 */
interface UseCase<out T, in Params> {
    suspend operator fun invoke(params: Params): T
}
