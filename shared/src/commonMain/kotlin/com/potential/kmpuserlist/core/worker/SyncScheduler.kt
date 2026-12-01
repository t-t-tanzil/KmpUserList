package com.potential.kmpuserlist.core.worker

import com.potential.kmpuserlist.core.platform.PlatformContext

/**
 * The safety net: retries pending rows now and then, even if nothing else triggers a sync.
 * `expect class` because each platform schedules background work in its own way.
 */
expect class SyncScheduler(context: PlatformContext) {
    fun schedulePeriodic()
}
