package com.mobilekeyboard.app.keys

enum class ShiftMode { OFF, ONE_SHOT, LOCKED }

/**
 * Sticky Shift: one tap applies to the next non-modifier key only; two taps
 * within [doubleTapWindowMs] lock it on until the next tap.
 */
class ShiftState(private val doubleTapWindowMs: Long = 300L) {
    var mode: ShiftMode = ShiftMode.OFF
        private set

    private var lastTapAtMs: Long? = null

    val isActive: Boolean get() = mode != ShiftMode.OFF

    fun onShiftTap(nowMs: Long) {
        val last = lastTapAtMs
        mode = when (mode) {
            ShiftMode.OFF -> ShiftMode.ONE_SHOT
            ShiftMode.ONE_SHOT ->
                if (last != null && nowMs - last <= doubleTapWindowMs) ShiftMode.LOCKED else ShiftMode.OFF
            ShiftMode.LOCKED -> ShiftMode.OFF
        }
        lastTapAtMs = nowMs
    }

    /**
     * Called when a non-modifier key goes down. Returns whether Shift applies
     * to that key, releasing a one-shot Shift.
     */
    fun consumeForKey(): Boolean {
        val active = isActive
        if (mode == ShiftMode.ONE_SHOT) mode = ShiftMode.OFF
        return active
    }
}
