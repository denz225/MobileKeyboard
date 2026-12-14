package com.mobilekeyboard.app.keys

/**
 * Maps characters to HID key strokes for a host using the Windows
 * "United Kingdom" keyboard layout.
 */
object UkLayout {
    private const val SHIFT = HidCodes.MOD_LEFT_SHIFT

    private val unshifted: Map<Char, Int> = buildMap {
        for (c in 'a'..'z') put(c, 0x04 + (c - 'a'))
        for (c in '1'..'9') put(c, 0x1E + (c - '1'))
        put('0', 0x27)
        put(' ', HidCodes.SPACE)
        put('-', 0x2D)
        put('=', 0x2E)
        put('[', 0x2F)
        put(']', 0x30)
        put('#', 0x32)
        put(';', 0x33)
        put('\'', 0x34)
        put('`', 0x35)
        put(',', 0x36)
        put('.', 0x37)
        put('/', 0x38)
        put('\\', 0x64)
    }

    private val shifted: Map<Char, Int> = buildMap {
        for (c in 'A'..'Z') put(c, 0x04 + (c - 'A'))
        put('!', 0x1E)
        put('"', 0x1F)
        put('£', 0x20)
        put('$', 0x21)
        put('%', 0x22)
        put('^', 0x23)
        put('&', 0x24)
        put('*', 0x25)
        put('(', 0x26)
        put(')', 0x27)
        put('_', 0x2D)
        put('+', 0x2E)
        put('{', 0x2F)
        put('}', 0x30)
        put('~', 0x32)
        put(':', 0x33)
        put('@', 0x34)
        put('¬', 0x35)
        put('<', 0x36)
        put('>', 0x37)
        put('?', 0x38)
        put('|', 0x64)
    }

    /** The stroke that types [c] on a UK-layout host, or null if unsupported. */
    fun strokeFor(c: Char): KeyStroke? {
        unshifted[c]?.let { return KeyStroke(0, it) }
        shifted[c]?.let { return KeyStroke(SHIFT, it) }
        return null
    }
}
