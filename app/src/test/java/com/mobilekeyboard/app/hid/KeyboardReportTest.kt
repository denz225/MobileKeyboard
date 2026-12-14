package com.mobilekeyboard.app.hid

import com.mobilekeyboard.app.keys.HidCodes
import com.mobilekeyboard.app.keys.KeyStroke
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardReportTest {
    @Test
    fun pressReportCarriesModifierAndKey() {
        val report = KeyboardReport.press(KeyStroke(HidCodes.MOD_LEFT_SHIFT, 0x34))
        assertArrayEquals(byteArrayOf(0x02, 0, 0x34, 0, 0, 0, 0, 0), report)
    }

    @Test
    fun releaseReportIsAllZero() {
        assertArrayEquals(ByteArray(8), KeyboardReport.release())
    }

    @Test
    fun descriptorIsAKeyboardCollectionWithReportId() {
        val d = KeyboardReport.DESCRIPTOR
        assertEquals(0x05.toByte(), d[0])
        assertEquals(0x06.toByte(), d[3])
        assertEquals(0x85.toByte(), d[6])
        assertEquals(KeyboardReport.REPORT_ID.toByte(), d[7])
        assertEquals(0xC0.toByte(), d.last())
    }
}
