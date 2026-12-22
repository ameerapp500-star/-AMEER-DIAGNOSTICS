package com.ameer.diagnostics.obd

import org.junit.Assert.*
import org.junit.Test

class ObdResponseParserTest {
    @Test fun parsesSupportedPidsAndNextBlock() {
        val parsed = ObdResponseParser.parseSupportedPidBlock("41 00 BE 3E B8 13", 0x00)
        assertNotNull(parsed)
        assertEquals(setOf(1, 3, 4, 5, 6, 7, 11, 12, 13, 14, 15, 17, 19, 20, 21, 28, 31, 32), parsed!!.supportedPids)
        assertTrue(parsed.hasNextBlock)
        assertEquals(0x20, ObdResponseParser.nextSupportedPidBase(parsed))
    }

    @Test fun nextBlockFlagUsesRequestedBase() {
        val block = ObdResponseParser.parseSupportedPidBlock("41 20 80 00 00 01", 0x20)!!
        assertTrue(block.hasNextBlock)
        assertEquals(0x40, ObdResponseParser.nextSupportedPidBase(block))
    }

    @Test fun parsesDtcResponse() {
        val dtcs = ObdResponseParser.parseDtcResponse("43 01 01 00 00", 0x03, "stored")
        assertEquals("P0101", dtcs.first().code)
        assertEquals(1, dtcs.size)
    }

    @Test fun rejectsInvalidVinPayload() {
        assertNull(ObdResponseParser.parseVinReassembled("49 02 01 31 32 33"))
        assertNull(ObdResponseParser.parseVinReassembled("49 02 02 31 32 33"))
    }

    @Test fun parsesValidVinPayload() {
        assertEquals("1HGCM82633A004352", ObdResponseParser.parseVinReassembled("49 02 01 31 48 47 43 4D 38 32 36 33 33 41 30 30 34 33 35 32"))
    }
}
