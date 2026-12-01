package com.potential.kmpuserlist.features.user_list.sync

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.util.left
import com.potential.kmpuserlist.features.user_list.domain.usecase.SyncUsersUseCase
import com.potential.kmpuserlist.features.user_list.testdoubles.MockUserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/** Runs on virtual time: 45 "minutes" pass instantly. */
@OptIn(ExperimentalCoroutinesApi::class)
class PeriodicSyncSchedulerTest {
    private val repository = MockUserRepository()

    private fun TestScope.scheduler() =
        PeriodicSyncScheduler(SyncUsersUseCase(repository), backgroundScope, interval = 15.minutes)

    private fun TestScope.wait(time: Duration) {
        advanceTimeBy(time)
        runCurrent()
    }

    @Test
    fun `syncs once per interval, not right away`() = runTest {
        scheduler().schedulePeriodic()

        wait(14.minutes)
        assertEquals(0, repository.syncCalls)

        wait(1.minutes)
        assertEquals(1, repository.syncCalls)

        wait(30.minutes)
        assertEquals(3, repository.syncCalls)
    }

    @Test
    fun `a failed sync does not stop the loop`() = runTest {
        repository.syncResult = Failure.CacheFailure("Database locked").left()

        scheduler().schedulePeriodic()
        wait(45.minutes)

        assertEquals(3, repository.syncCalls)
    }

    @Test
    fun `scheduling again does not start a second loop`() = runTest {
        val scheduler = scheduler()

        scheduler.schedulePeriodic()
        scheduler.schedulePeriodic()
        wait(15.minutes)

        assertEquals(1, repository.syncCalls)
    }
}
