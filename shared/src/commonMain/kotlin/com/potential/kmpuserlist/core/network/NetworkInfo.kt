package com.potential.kmpuserlist.core.network

import com.potential.kmpuserlist.core.platform.PlatformContext
import kotlinx.coroutines.flow.Flow

/**
 * Real-time connectivity monitoring, mirroring connectivity_plus in the Flutter version.
 */
expect class NetworkInfo(context: PlatformContext) {
    fun isConnected(): Boolean
    fun observe(): Flow<Boolean>
}
