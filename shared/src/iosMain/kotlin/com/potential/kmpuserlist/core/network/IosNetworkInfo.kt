package com.potential.kmpuserlist.core.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** iOS actual intentionally stubbed — no iOS app target in this repo yet */
class IosNetworkInfo : NetworkInfo {
    private val connected = MutableStateFlow(true)

    override fun isConnected(): Boolean = connected.value

    override fun observe(): Flow<Boolean> = connected
}
