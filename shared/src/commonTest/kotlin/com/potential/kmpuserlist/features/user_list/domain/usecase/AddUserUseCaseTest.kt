package com.potential.kmpuserlist.features.user_list.domain.usecase

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.core.util.right
import com.potential.kmpuserlist.features.user_list.testdoubles.MockUserRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class AddUserUseCaseTest {
    private val repository = MockUserRepository()
    private val addUser = AddUserUseCase(repository)

    private suspend fun assertRejected(name: String, age: Int, message: String) {
        val left = assertIs<Either.Left<*>>(addUser(AddUserParams(name, age)))
        val failure = assertIs<Failure.ValidationFailure>(left.value)
        assertEquals(message, failure.message)
        assertTrue(repository.addCalls.isEmpty(), "repository must not be called")
    }

    @Test
    fun `blank name is rejected`() = runTest {
        assertRejected("   ", 30, "Name cannot be empty")
    }

    @Test
    fun `name with a number is rejected`() = runTest {
        assertRejected("R2D2", 30, "Name cannot contain numbers")
    }

    @Test
    fun `age 0 and age 151 are rejected`() = runTest {
        assertRejected("Alice", 0, "Enter a valid age (1–150)")
        assertRejected("Alice", 151, "Enter a valid age (1–150)")
    }

    @Test
    fun `age 1 and age 150 are accepted`() = runTest {
        addUser(AddUserParams("Alice", 1))
        addUser(AddUserParams("Alice", 150))

        assertEquals(listOf("Alice" to 1, "Alice" to 150), repository.addCalls)
    }

    @Test
    fun `valid input is saved once with the name trimmed`() = runTest {
        val result = addUser(AddUserParams("  Anne-Marie O'Brien  ", 30))

        assertEquals<Either<Failure, Unit>>(Unit.right(), result)
        assertEquals(listOf("Anne-Marie O'Brien" to 30), repository.addCalls)
    }
}
