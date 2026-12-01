package com.potential.kmpuserlist.features.user_list.data.repository

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.core.util.right
import com.potential.kmpuserlist.features.user_list.domain.entity.SyncResult
import com.potential.kmpuserlist.features.user_list.testdoubles.FakeNetworkInfo
import com.potential.kmpuserlist.features.user_list.testdoubles.FakeUserLocalSource
import com.potential.kmpuserlist.features.user_list.testdoubles.FakeUserRemoteSource
import com.potential.kmpuserlist.features.user_list.domain.entity.UserEntity
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UserRepositoryImplTest {
    private val local = FakeUserLocalSource()
    private val remote = FakeUserRemoteSource()
    private val network = FakeNetworkInfo()
    private val repository = UserRepositoryImpl(local, remote, network)

    private val saved: Either<Failure, Unit> = Unit.right()

    @Test
    fun `offline add saves locally and never calls the server`() = runTest {
        network.online = false

        assertEquals(saved, repository.addUser("Alice", 30))

        assertFalse(local.rows.single().isSynced)
        assertTrue(remote.received.isEmpty())
    }

    @Test
    fun `online add marks the row as synced`() = runTest {
        repository.addUser("Alice", 30)

        assertTrue(local.rows.single().isSynced)
        assertEquals(101L, local.rows.single().remoteId)
    }

    @Test
    fun `online add keeps the row pending when the server fails`() = runTest {
        remote.failuresLeft = 1

        // Still a success for the user: the data is safe on the device.
        assertEquals(saved, repository.addUser("Alice", 30))

        assertFalse(local.rows.single().isSynced)
    }

    @Test
    fun `cancellation is passed on and not treated as a failed request`() = runTest {
        remote.failuresLeft = 1
        remote.error = CancellationException("screen closed")

        assertFailsWith<CancellationException> { repository.addUser("Alice", 30) }
    }

    @Test
    fun `sync reports how many were sent and how many are still pending`() = runTest {
        local.insert("Alice", 30)
        local.insert("Bob", 40)
        remote.failuresLeft = 1

        val result = repository.syncPendingUsers()

        assertEquals<Either<Failure, SyncResult>>(SyncResult(synced = 1, stillPending = 1).right(), result)
    }

    @Test
    fun `two syncs at the same time send each row only once`() = runTest {
        local.insert("Alice", 30)
        remote.responseTimeMillis = 50

        coroutineScope {
            launch { repository.syncPendingUsers() }
            launch { repository.syncPendingUsers() }
        }

        assertEquals(1, remote.received.size)
    }

    @Test
    fun `users come out as domain entities, not database rows`() = runTest {
        repository.addUser("Alice", 30)

        assertEquals(
            listOf(UserEntity(localId = 1, remoteId = 101, name = "Alice", age = 30, isSynced = true)),
            repository.observeUsers().first()
        )
    }

    @Test
    fun `offline sync makes no calls and reports everything pending`() = runTest {
        local.insert("Alice", 30)
        network.online = false

        val result = repository.syncPendingUsers()

        assertEquals<Either<Failure, SyncResult>>(SyncResult(synced = 0, stillPending = 1).right(), result)
        assertTrue(remote.received.isEmpty())
    }
}
