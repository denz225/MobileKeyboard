package com.mobilekeyboard.app.keys

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UkLayoutTest {
    private val shift = HidCodes.MOD_LEFT_SHIFT

    @Test
    fun lettersAndDigits() {
        assertEquals(KeyStroke(0, 0x04), UkLayout.strokeFor('a'))
        assertEquals(KeyStroke(0, 0x1D), UkLayout.strokeFor('z'))
        assertEquals(KeyStroke(shift, 0x04), UkLayout.strokeFor('A'))
        assertEquals(KeyStroke(0, 0x1E), UkLayout.strokeFor('1'))
        assertEquals(KeyStroke(0, 0x26), UkLayout.strokeFor('9'))
        assertEquals(KeyStroke(0, 0x27), UkLayout.strokeFor('0'))
        assertEquals(KeyStroke(0, 0x2C), UkLayout.strokeFor(' '))
    }

    @Test
    fun everySymbolMapsToItsUkKey() {
        val expected = mapOf(
            '!' to KeyStroke(shift, 0x1E),
            '"' to KeyStroke(shift, 0x1F),
            '£' to KeyStroke(shift, 0x20),
            '$' to KeyStroke(shift, 0x21),
            '%' to KeyStroke(shift, 0x22),
            '^' to KeyStroke(shift, 0x23),
            '&' to KeyStroke(shift, 0x24),
            '*' to KeyStroke(shift, 0x25),
            '(' to KeyStroke(shift, 0x26),
            ')' to KeyStroke(shift, 0x27),
            '-' to KeyStroke(0, 0x2D),
            '_' to KeyStroke(shift, 0x2D),
            '=' to KeyStroke(0, 0x2E),
            '+' to KeyStroke(shift, 0x2E),
            '[' to KeyStroke(0, 0x2F),
            ']' to KeyStroke(0, 0x30),
            '{' to KeyStroke(shift, 0x2F),
            '}' to KeyStroke(shift, 0x30),
            ';' to KeyStroke(0, 0x33),
            ':' to KeyStroke(shift, 0x33),
            '\'' to KeyStroke(0, 0x34),
            '@' to KeyStroke(shift, 0x34),
            '#' to KeyStroke(0, 0x32),
            '~' to KeyStroke(shift, 0x32),
            ',' to KeyStroke(0, 0x36),
            '<' to KeyStroke(shift, 0x36),
            '.' to KeyStroke(0, 0x37),
            '>' to KeyStroke(shift, 0x37),
            '/' to KeyStroke(0, 0x38),
            '?' to KeyStroke(shift, 0x38),
            '\\' to KeyStroke(0, 0x64),
            '|' to KeyStroke(shift, 0x64),
            '`' to KeyStroke(0, 0x35),
            '¬' to KeyStroke(shift, 0x35),
        )
        assertEquals(34, expected.size)
        for ((char, stroke) in expected) {
            assertEquals("char $char", stroke, UkLayout.strokeFor(char))
        }
    }

    @Test
    fun unsupportedCharacterHasNoStroke() {
        assertNull(UkLayout.strokeFor('€'))
    }
}
