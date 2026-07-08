package com.potential.kmpuserlist.core.util

sealed class Either<out L, out R> {
    data class Left<out L>(val value: L) : Either<L, Nothing>()
    data class Right<out R>(val value: R) : Either<Nothing, R>()

    inline fun <T> fold(ifLeft: (L) -> T, ifRight: (R) -> T): T = when (this) {
        is Left -> ifLeft(value)
        is Right -> ifRight(value)
    }
}

fun <R> R.right(): Either<Nothing, R> = Either.Right(this)
fun <L> L.left(): Either<L, Nothing> = Either.Left(this)
