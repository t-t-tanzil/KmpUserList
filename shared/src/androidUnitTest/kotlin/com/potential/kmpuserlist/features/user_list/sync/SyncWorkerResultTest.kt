package com.potential.kmpuserlist.features.user_list.sync

import androidx.work.ListenableWorker.Result
import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.util.left
import com.potential.kmpuserlist.core.util.right
import com.potential.kmpuserlist.features.user_list.domain.entity.SyncResult
import kotlin.test.Test
import kotlin.test.assertEquals

/** What the background worker tells WorkManager after a sync. */
class SyncWorkerResultTest {

    @Test
    fun `everything sent - done until the next period`() {
        assertEquals(Result.success(), SyncResult(synced = 2, stillPending = 0).right().toWorkResult())
    }

    @Test
    fun `rows still pending - retry with backoff`() {
        assertEquals(Result.retry(), SyncResult(synced = 1, stillPending = 1).right().toWorkResult())
    }

    @Test
    fun `the sync itself failed - retry with backoff`() {
        assertEquals(Result.retry(), Failure.CacheFailure("Database locked").left().toWorkResult())
    }
}
