package com.ameer.diagnostics.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObdDecodersTest {
    @Test fun decodesRpm() {
        assertEquals(1726.0, ObdDecoders.decodeRpm(0x1A, 0xF8).value, 0.001)
    }

    @Test fun decodesSpeed() {
        assertEquals(100.0, ObdDecoders.decodeSpeed(100).value, 0.001)
    }

    @Test fun decodesCoolantTemperature() {
        assertEquals(90.0, ObdDecoders.decodeCoolant(130).value, 0.001)
    }

    @Test fun parsesHexBytes() {
        assertEquals(listOf(0x41, 0x0C, 0x1A, 0xF8), ObdDecoders.parseHexBytes("41 0C 1A F8\r>"))
    }

    @Test fun decodesPowertrainDtc() {
        val codes = ObdDecoders.decodeDtcPairs(listOf(0x01, 0x01), "stored")
        assertEquals("P0101", codes.single().code)
    }

    @Test fun ignoresZeroDtcPadding() {
        assertTrue(ObdDecoders.decodeDtcPairs(listOf(0, 0), "stored").isEmpty())
    }
}
