package com.potential.kmpuserlist.core.network

import kotlinx.coroutines.flow.Flow

/**
 * Connectivity, one implementation per platform.
 *
 * An interface rather than `expect class` because tests need to fake it: an expect class
 * cannot be substituted. DatabaseDriverFactory and SyncScheduler stay `expect` because
 * no test needs to replace them.
 */
interface NetworkInfo {
    fun isConnected(): Boolean

    /** Emits the current state, then every change. */
    fun observe(): Flow<Boolean>
}
