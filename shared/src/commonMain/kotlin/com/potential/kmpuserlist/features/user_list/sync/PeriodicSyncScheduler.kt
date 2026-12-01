package com.potential.kmpuserlist.features.user_list.sync

import com.potential.kmpuserlist.features.user_list.domain.usecase.SyncUsersUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * A plain coroutine loop, for platforms without a background-work system (desktop).
 * It runs only while the app runs. Failed rows are simply tried again on the next round.
 */
class PeriodicSyncScheduler(
    private val syncUsers: SyncUsersUseCase,
    private val scope: CoroutineScope,
    private val interval: Duration = 15.minutes
) : SyncScheduler {

    private var loop: Job? = null

    override fun schedulePeriodic() {
        if (loop?.isActive == true) return // same as WorkManager's KEEP
        loop = scope.launch {
            while (true) {
                delay(interval)
                syncUsers(Unit)
            }
        }
    }
}
