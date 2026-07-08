package com.potential.kmpuserlist.core.network

import com.potential.kmpuserlist.core.platform.PlatformContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Placeholder actual: always reports "online". Wire up NWPathMonitor once an iOS
 * app target is added to this project (only Android was requested/verified).
 */
actual class NetworkInfo actual constructor(context: PlatformContext) {
    private val connected = MutableStateFlow(true)

    actual fun isConnected(): Boolean = connected.value

    actual fun observe(): Flow<Boolean> = connected
}
