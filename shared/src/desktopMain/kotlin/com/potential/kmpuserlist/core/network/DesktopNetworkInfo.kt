package com.potential.kmpuserlist.core.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Plain JVM has no OS-level connectivity callback, so this polls a lightweight
 * TCP connect instead of registering a system listener.
 */
class DesktopNetworkInfo : NetworkInfo {

    override fun isConnected(): Boolean = try {
        Socket().use { socket ->
            socket.connect(InetSocketAddress("8.8.8.8", 53), 1500)
            true
        }
    } catch (e: IOException) {
        false
    }

    override fun observe(): Flow<Boolean> = flow {
        while (true) {
            emit(isConnected())
            delay(3_000)
        }
    }
        .distinctUntilChanged()
        .flowOn(Dispatchers.IO) // the socket connect blocks; keep it off the UI thread
}
