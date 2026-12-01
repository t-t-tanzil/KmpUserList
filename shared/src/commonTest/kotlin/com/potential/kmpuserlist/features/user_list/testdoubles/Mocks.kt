package com.potential.kmpuserlist.features.user_list.testdoubles

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.core.util.right
import com.potential.kmpuserlist.features.user_list.domain.entity.SyncResult
import com.potential.kmpuserlist.features.user_list.domain.entity.UserEntity
import com.potential.kmpuserlist.features.user_list.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Mocks: they have no behaviour of their own. A test sets the answers they give and then
// checks which calls were made. Written by hand: mocking libraries such as MockK run only
// on the JVM, and these tests run on every target.

class MockUserRepository : UserRepository {

    // Answers. Change them before acting to script a scenario.
    val users = MutableStateFlow<List<UserEntity>>(emptyList())
    var addResult: Either<Failure, Unit> = Unit.right()
    var deleteResult: Either<Failure, Unit> = Unit.right()
    var syncResult: Either<Failure, SyncResult> = SyncResult(synced = 0, stillPending = 0).right()

    // Calls, in order.
    val addCalls = mutableListOf<Pair<String, Int>>()
    val deleteCalls = mutableListOf<Long>()
    var syncCalls = 0
        private set

    override fun observeUsers(): Flow<List<UserEntity>> = users

    override suspend fun addUser(name: String, age: Int): Either<Failure, Unit> {
        addCalls += name to age
        return addResult
    }

    override suspend fun deleteUser(localId: Long): Either<Failure, Unit> {
        deleteCalls += localId
        return deleteResult
    }

    override suspend fun syncPendingUsers(): Either<Failure, SyncResult> {
        syncCalls++
        return syncResult
    }
}
