package com.potential.kmpuserlist.core.usecase

interface UseCase<out T, in Params> {
    suspend operator fun invoke(params: Params): T
}
