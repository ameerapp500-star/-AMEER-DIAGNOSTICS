package com.ameer.diagnostics.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DtcDecoderTest {
    @Test fun decodesP0101() {
        assertEquals("P0101", ObdDecoders.decodeDtcPairs(listOf(0x01, 0x01), "stored").single().code)
    }

    @Test fun decodesChassisFamily() {
        assertEquals("C1234", ObdDecoders.decodeDtcPairs(listOf(0x52, 0x34), "stored").single().code)
    }

    @Test fun skipsPaddingBytes() {
        assertTrue(ObdDecoders.decodeDtcPairs(listOf(0x00, 0x00), "stored").isEmpty())
    }
}
