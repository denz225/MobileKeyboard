package com.mobilekeyboard.app.keys

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShiftStateTest {
    @Test
    fun oneTapAppliesToNextKeyOnly() {
        val shift = ShiftState()
        shift.onShiftTap(1_000)
        assertEquals(ShiftMode.ONE_SHOT, shift.mode)
        assertTrue(shift.consumeForKey())
        assertEquals(ShiftMode.OFF, shift.mode)
        assertFalse(shift.consumeForKey())
    }

    @Test
    fun doubleTapWithin300msLocks() {
        val shift = ShiftState()
        shift.onShiftTap(1_000)
        shift.onShiftTap(1_300)
        assertEquals(ShiftMode.LOCKED, shift.mode)
        assertTrue(shift.consumeForKey())
        assertTrue(shift.consumeForKey())
        assertEquals(ShiftMode.LOCKED, shift.mode)
    }

    @Test
    fun slowSecondTapTurnsShiftOff() {
        val shift = ShiftState()
        shift.onShiftTap(1_000)
        shift.onShiftTap(1_301)
        assertEquals(ShiftMode.OFF, shift.mode)
    }

    @Test
    fun tapWhileLockedTurnsShiftOff() {
        val shift = ShiftState()
        shift.onShiftTap(1_000)
        shift.onShiftTap(1_100)
        shift.onShiftTap(5_000)
        assertEquals(ShiftMode.OFF, shift.mode)
        assertFalse(shift.consumeForKey())
    }
}
