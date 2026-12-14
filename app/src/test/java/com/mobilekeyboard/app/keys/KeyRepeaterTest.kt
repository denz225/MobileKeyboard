package com.mobilekeyboard.app.keys

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KeyRepeaterTest {
    @Test
    fun sendsOnceThenRepeatsEvery50msAfter500msUntilReleased() = runTest {
        var sends = 0
        val repeater = KeyRepeater(this)

        repeater.press { sends++ }
        assertEquals(1, sends)

        advanceTimeBy(499)
        runCurrent()
        assertEquals(1, sends)

        advanceTimeBy(1)
        runCurrent()
        assertEquals(2, sends)

        advanceTimeBy(49)
        runCurrent()
        assertEquals(2, sends)

        advanceTimeBy(1)
        runCurrent()
        assertEquals(3, sends)

        advanceTimeBy(100)
        runCurrent()
        assertEquals(5, sends)

        repeater.release()
        advanceTimeBy(1_000)
        runCurrent()
        assertEquals(5, sends)
    }

    @Test
    fun quickTapSendsExactlyOnce() = runTest {
        var sends = 0
        val repeater = KeyRepeater(this)
        repeater.press { sends++ }
        advanceTimeBy(100)
        repeater.release()
        advanceTimeBy(1_000)
        runCurrent()
        assertEquals(1, sends)
    }
}
