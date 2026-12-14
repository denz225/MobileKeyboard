package com.mobilekeyboard.app.keys

/** HID keyboard usage IDs and modifier bits used by the app. */
object HidCodes {
    const val MOD_LEFT_SHIFT = 0x02

    const val ENTER = 0x28
    const val BACKSPACE = 0x2A
    const val TAB = 0x2B
    const val SPACE = 0x2C
    const val RIGHT_ARROW = 0x4F
    const val LEFT_ARROW = 0x50
    const val DOWN_ARROW = 0x51
    const val UP_ARROW = 0x52
}

/** One key press to send to the host: a modifier byte plus one key code. */
data class KeyStroke(val modifiers: Int, val keyCode: Int) {
    fun withShift(): KeyStroke = copy(modifiers = modifiers or HidCodes.MOD_LEFT_SHIFT)
}
