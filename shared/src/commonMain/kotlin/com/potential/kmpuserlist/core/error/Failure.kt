package com.potential.kmpuserlist.core.error

sealed class Failure(val message: String) {
    class CacheFailure(reason: String) : Failure(reason)
    class ServerFailure(reason: String) : Failure(reason)
}
