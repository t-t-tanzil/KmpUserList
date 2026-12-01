package com.potential.kmpuserlist.core.worker

import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.potential.kmpuserlist.core.platform.PlatformContext
import java.util.concurrent.TimeUnit

/** WorkManager keeps the schedule even after the app process is gone. */
actual class SyncScheduler actual constructor(private val context: PlatformContext) {

    actual fun schedulePeriodic() {
        // 15 minutes is the shortest interval WorkManager allows.
        val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "sync_users_periodic",
            ExistingPeriodicWorkPolicy.KEEP, // called on every launch; don't restart the timer
            request
        )
    }
}
