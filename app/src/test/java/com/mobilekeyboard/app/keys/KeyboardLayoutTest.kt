package com.mobilekeyboard.app.keys

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class KeyboardLayoutTest {
    private fun labels(page: Page, shift: Boolean = false) =
        KeyboardLayout.rows(page).map { row -> row.map { KeyboardLayout.label(it, shift) } }

    @Test
    fun lettersPageRows() {
        assertEquals(
            listOf(
                "1 2 3 4 5 6 7 8 9 0".split(" "),
                "q w e r t y u i o p".split(" "),
                "a s d f g h j k l".split(" "),
                listOf("Shift", "z", "x", "c", "v", "b", "n", "m", "⌫"),
                listOf("?123", "Tab", "Space", "←", "↑", "↓", "→", "Enter"),
            ),
            labels(Page.LETTERS),
        )
    }

    @Test
    fun shiftShowsCapitalLettersButNotDigits() {
        val rows = labels(Page.LETTERS, shift = true)
        assertEquals("1", rows[0][0])
        assertEquals("Q", rows[1][0])
        assertEquals("M", rows[3][7])
    }

    @Test
    fun symbolsPageHasExactlyTheUkSymbols() {
        val chars = KeyboardLayout.symbols.flatten().filterIsInstance<Key.Literal>().map { it.char }
        assertEquals("!\"£$%^&*()-_=+[]{};:'@#~,<.>/?\\|`¬".toList(), chars)
        val others = KeyboardLayout.symbols.flatten().filterNot { it is Key.Literal }
            .map { KeyboardLayout.label(it, false) }
        assertEquals(listOf("⌫", "ABC", "Space", "Enter"), others)
    }

    @Test
    fun everyCharacterKeyHasAStroke() {
        (KeyboardLayout.letters + KeyboardLayout.symbols).flatten().forEach { key ->
            if (key is Key.Typing || key is Key.Literal || key is Key.Special) {
                assertNotNull("$key", KeyboardLayout.strokeFor(key, false))
            }
        }
    }

    @Test
    fun shiftAppliesToTypingAndSpecialKeysOnly() {
        val shift = HidCodes.MOD_LEFT_SHIFT
        assertEquals(KeyStroke(shift, 0x04), KeyboardLayout.strokeFor(Key.Typing('a'), true))
        assertEquals(KeyStroke(shift, 0x1E), KeyboardLayout.strokeFor(Key.Typing('1'), true))
        assertEquals(
            KeyStroke(shift, HidCodes.TAB),
            KeyboardLayout.strokeFor(Key.Special("Tab", HidCodes.TAB), true),
        )
        // A literal symbol always types exactly that symbol.
        assertEquals(KeyStroke(0, 0x2D), KeyboardLayout.strokeFor(Key.Literal('-'), true))
    }

    @Test
    fun pageAndModifierKeysSendNothing() {
        assertNull(KeyboardLayout.strokeFor(Key.Shift, false))
        assertNull(KeyboardLayout.strokeFor(Key.ToSymbols, false))
        assertNull(KeyboardLayout.strokeFor(Key.ToLetters, false))
    }
}
