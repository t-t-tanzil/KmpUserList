package com.potential.kmpuserlist.core.worker

import com.potential.kmpuserlist.core.platform.PlatformContext

/**
 * Schedules background sync of pending rows, mirroring workmanager in the Flutter version.
 */
expect class SyncScheduler(context: PlatformContext) {
    fun schedulePeriodic()
    fun triggerImmediate()
}
