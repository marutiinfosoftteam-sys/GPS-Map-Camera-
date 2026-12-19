package com.example.gpsmapcamera.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest

/** What Android knows about the connection. */
internal enum class Connection {
    NONE,

    /** Connected, but Android hasn't confirmed (yet) that the internet can be reached. */
    UNCONFIRMED,
    CONFIRMED
}

/** Whether the phone really reaches the internet. The app only works while [isOnline] is true. */
class InternetMonitor(context: Context, scope: CoroutineScope) {

    private val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val connection: Flow<Connection> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                trySend(capabilities.toConnection())
            }

            override fun onLost(network: Network) {
                trySend(Connection.NONE)
            }
        }
        trySend(currentConnection())
        val registered = runCatching { manager.registerDefaultNetworkCallback(callback) }
            .onFailure { Log.e("GpsMapCamera", "Can't watch the connection", it) }
            .isSuccess
        awaitClose { if (registered) runCatching { manager.unregisterNetworkCallback(callback) } }
    }

    val isOnline: StateFlow<Boolean> = connection
        .conflate()
        .distinctUntilChanged()
        .toOnline(::reachesInternet)
        .flowOn(Dispatchers.IO)
        .stateIn(scope, SharingStarted.Eagerly, currentConnection() != Connection.NONE)

    private fun currentConnection(): Connection = runCatching {
        manager.getNetworkCapabilities(manager.activeNetwork)?.toConnection()
    }.getOrNull() ?: Connection.NONE

    private fun NetworkCapabilities.toConnection(): Connection = when {
        !hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> Connection.NONE
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) -> Connection.CONFIRMED
        else -> Connection.UNCONFIRMED
    }

    /** Asks two independent services; over HTTPS a Wi-Fi login page can't answer in their place. */
    private fun reachesInternet(): Boolean = PROBES.any { address ->
        runCatching {
            val connection = URL(address).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = PROBE_TIMEOUT_MS
                connection.readTimeout = PROBE_TIMEOUT_MS
                connection.instanceFollowRedirects = false
                connection.useCaches = false
                connection.responseCode in 200..299
            } finally {
                connection.disconnect()
            }
        }.getOrDefault(false)
    }

    private companion object {
        const val PROBE_TIMEOUT_MS = 4_000
        val PROBES = listOf("https://www.google.com/generate_204", "https://www.cloudflare.com/cdn-cgi/trace")
    }
}

private const val SWITCH_GRACE_MS = 1_500L
private const val RECHECK_MS = 5_000L

/**
 * Android's check alone isn't reliable: it can fail for a while although the internet works. So an
 * unconfirmed connection is tested with [probe], and only two failures in a row count as offline.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun Flow<Connection>.toOnline(probe: () -> Boolean): Flow<Boolean> = transformLatest { connection ->
    when (connection) {
        Connection.CONFIRMED -> emit(true)
        Connection.NONE -> {
            // Switching between Wi-Fi and mobile data drops the connection for a moment.
            delay(SWITCH_GRACE_MS)
            emit(false)
        }
        Connection.UNCONFIRMED -> {
            var failures = 0
            while (true) {
                failures = if (probe()) 0 else failures + 1
                if (failures == 0) emit(true) else if (failures >= 2) emit(false)
                delay(if (failures == 1) SWITCH_GRACE_MS else RECHECK_MS)
            }
        }
    }
}
