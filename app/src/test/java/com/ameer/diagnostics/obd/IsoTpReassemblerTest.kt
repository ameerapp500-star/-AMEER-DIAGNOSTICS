package com.ameer.diagnostics.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IsoTpReassemblerTest {
    @Test fun reassemblesFirstAndConsecutiveFrames() {
        val decoder = IsoTpReassembler()
        assertNull(decoder.acceptHex("10 0A 49 02 01 31 48 47"))
        assertEquals(listOf(0x49, 0x02, 0x01, 0x31, 0x48, 0x47, 0x43, 0x4D, 0x38, 0x32),
            decoder.acceptHex("21 43 4D 38 32"))
    }

    @Test fun decodesSingleFrame() {
        assertEquals(listOf(0x41, 0x0D, 0x2A), IsoTpReassembler().acceptHex("03 41 0D 2A"))
    }

    @Test fun rejectsOutOfOrderConsecutiveFrameAndResets() {
        val decoder = IsoTpReassembler()
        assertNull(decoder.acceptHex("10 08 01 02 03 04 05 06"))
        assertNull(decoder.acceptHex("22 07 08"))
        assertNull(decoder.acceptHex("21 07 08"))
    }
}
