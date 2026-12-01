package com.potential.kmpuserlist.core.error

sealed class Failure(val message: String) {
    class CacheFailure(reason: String) : Failure(reason)
    class ServerFailure(reason: String) : Failure(reason)

    /** The input breaks a business rule. The message is shown to the user as is. */
    class ValidationFailure(reason: String) : Failure(reason)
}
