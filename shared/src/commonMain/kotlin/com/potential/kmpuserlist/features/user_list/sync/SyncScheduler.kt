package com.potential.kmpuserlist.features.user_list.sync

/**
 * The safety net: retries pending rows now and then, even if nothing else triggers a sync.
 *
 * Like the screen, a scheduler is an entry point into the feature: it only calls
 * SyncUsersUseCase. An interface, so each platform plugs in its own way of running
 * background work.
 */
interface SyncScheduler {
    /** Safe to call on every launch: it never starts a second schedule. */
    fun schedulePeriodic()
}
