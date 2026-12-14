package com.mobilekeyboard.app.keys

/** A key on the on-screen keyboard. */
sealed interface Key {
    val weight: Float

    /** A letter or digit on the letters page. Shift applies to it. */
    data class Typing(val char: Char) : Key {
        override val weight: Float = 1f
    }

    /** A symbol on the symbols page. Always types exactly [char]. */
    data class Literal(val char: Char) : Key {
        override val weight: Float = 1f
    }

    /** A non-character key such as Enter or an arrow. Shift applies to it. */
    data class Special(val label: String, val keyCode: Int, override val weight: Float = 1f) : Key

    data object Shift : Key {
        override val weight: Float = 1.5f
    }

    data object ToSymbols : Key {
        override val weight: Float = 1.3f
    }

    data object ToLetters : Key {
        override val weight: Float = 1.5f
    }
}

enum class Page { LETTERS, SYMBOLS }

object KeyboardLayout {
    private val backspace = Key.Special("⌫", HidCodes.BACKSPACE, 1.5f)
    private val enter = Key.Special("Enter", HidCodes.ENTER, 1.5f)

    val letters: List<List<Key>> = listOf(
        "1234567890".map { Key.Typing(it) },
        "qwertyuiop".map { Key.Typing(it) },
        "asdfghjkl".map { Key.Typing(it) },
        listOf<Key>(Key.Shift) + "zxcvbnm".map { Key.Typing(it) } + backspace,
        listOf(
            Key.ToSymbols,
            Key.Special("Tab", HidCodes.TAB, 1.2f),
            Key.Special("Space", HidCodes.SPACE, 2.5f),
            Key.Special("←", HidCodes.LEFT_ARROW),
            Key.Special("↑", HidCodes.UP_ARROW),
            Key.Special("↓", HidCodes.DOWN_ARROW),
            Key.Special("→", HidCodes.RIGHT_ARROW),
            enter,
        ),
    )

    val symbols: List<List<Key>> = listOf(
        "!\"£$%^&*()".map { Key.Literal(it) },
        "-_=+[]{};:".map { Key.Literal(it) },
        "'@#~,<.>/".map { Key.Literal(it) },
        "?\\|`¬".map<Key> { Key.Literal(it) } + backspace,
        listOf(Key.ToLetters, Key.Special("Space", HidCodes.SPACE, 4f), enter),
    )

    fun rows(page: Page): List<List<Key>> = when (page) {
        Page.LETTERS -> letters
        Page.SYMBOLS -> symbols
    }

    /** Text shown on [key] given the current Shift state. */
    fun label(key: Key, shiftActive: Boolean): String = when (key) {
        is Key.Typing -> if (shiftActive && key.char.isLetter()) key.char.uppercase() else key.char.toString()
        is Key.Literal -> key.char.toString()
        is Key.Special -> key.label
        Key.Shift -> "Shift"
        Key.ToSymbols -> "?123"
        Key.ToLetters -> "ABC"
    }

    /** The stroke [key] sends, or null for keys that send nothing. */
    fun strokeFor(key: Key, shiftActive: Boolean): KeyStroke? = when (key) {
        is Key.Typing -> UkLayout.strokeFor(key.char)?.let { if (shiftActive) it.withShift() else it }
        is Key.Literal -> UkLayout.strokeFor(key.char)
        is Key.Special -> KeyStroke(0, key.keyCode).let { if (shiftActive) it.withShift() else it }
        Key.Shift, Key.ToSymbols, Key.ToLetters -> null
    }
}
