package com.potential.kmpuserlist.features.user_list.data.source

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/**
 * What every UserLocalSource must do. The fake and the real SQLDelight source both run
 * these tests, so the repository tests (which use the fake) can be trusted.
 */
abstract class UserLocalSourceContract {
    abstract fun createSource(): UserLocalSource

    private val source by lazy { createSource() }

    @Test
    fun `a new row gets its own id and starts as pending`() {
        val first = source.insert("Alice", 30)
        val second = source.insert("Bob", 40)

        assertNotEquals(first, second)
        val alice = source.selectPending().single { it.localId == first }
        assertEquals("Alice", alice.name)
        assertEquals(30L, alice.age)
        assertNull(alice.remoteId)
        assertFalse(alice.isSynced)
    }

    @Test
    fun `markSynced stores the server id and takes the row out of pending`() = runTest {
        val alice = source.insert("Alice", 30)
        val bob = source.insert("Bob", 40)

        source.markSynced(alice, remoteId = 11)

        assertEquals(listOf(bob), source.selectPending().map { it.localId })
        val synced = source.observeAll().first().single { it.localId == alice }
        assertTrue(synced.isSynced)
        assertEquals(11L, synced.remoteId)
    }

    @Test
    fun `delete removes only that row`() = runTest {
        val alice = source.insert("Alice", 30)
        val bob = source.insert("Bob", 40)

        source.delete(alice)

        assertEquals(listOf(bob), source.observeAll().first().map { it.localId })
    }

    @Test
    fun `the list shows the newest row first`() = runTest {
        source.insert("Alice", 30)
        source.insert("Bob", 40)

        assertEquals(listOf("Bob", "Alice"), source.observeAll().first().map { it.name })
    }

    // Real threads and a real timeout: the SQLDelight flow emits from Dispatchers.Default.
    @Test
    fun `the list updates by itself after a write`() = runTest {
        withContext(Dispatchers.Default) {
            withTimeout(5.seconds) {
                val emissions = Channel<Int>(Channel.UNLIMITED)
                val watcher = launch { source.observeAll().collect { emissions.send(it.size) } }

                assertEquals(0, emissions.receive())
                source.insert("Alice", 30)
                assertEquals(1, emissions.receive())

                watcher.cancel()
            }
        }
    }
}
