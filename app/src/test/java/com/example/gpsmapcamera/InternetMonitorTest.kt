package com.example.gpsmapcamera

import com.example.gpsmapcamera.data.network.Connection
import com.example.gpsmapcamera.data.network.toOnline
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InternetMonitorTest {

    private fun states(vararg connections: Connection, gapMs: Long = 100L) = flow {
        connections.forEach {
            emit(it)
            delay(gapMs)
        }
        awaitCancellation()
    }

    @Test
    fun confirmedConnectionIsOnlineWithoutTesting() = runBlocking {
        assertEquals(true, states(Connection.CONFIRMED).toOnline { error("not needed") }.first())
    }

    @Test
    fun missingConnectionIsOffline() = runBlocking {
        assertEquals(false, states(Connection.NONE).toOnline { true }.first())
    }

    @Test
    fun unconfirmedConnectionThatWorksStaysOnline() = runBlocking {
        assertEquals(true, states(Connection.UNCONFIRMED).toOnline { true }.first())
    }

    @Test
    fun oneFailedTestIsNotEnoughToGoOffline() = runBlocking {
        val answers = ArrayDeque(listOf(false, true))
        assertEquals(true, states(Connection.UNCONFIRMED).toOnline { answers.removeFirst() }.first())
    }

    @Test
    fun connectionWithoutInternetIsOffline() = runBlocking {
        assertEquals(false, states(Connection.UNCONFIRMED).toOnline { false }.first())
    }

    @Test
    fun shortGapWhileSwitchingNetworksIsIgnored() = runBlocking {
        val seen = states(Connection.CONFIRMED, Connection.NONE, Connection.CONFIRMED).toOnline { false }.take(2).toList()
        assertEquals(listOf(true, true), seen)
        assertNull(withTimeoutOrNull(300) { states(Connection.NONE).toOnline { false }.first() })
    }
}
