package com.ameer.diagnostics.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ObdResponseParserTest {
    @Test fun parsesSupportedPids() {
        val parsed = ObdResponseParser.parseSupportedPidBlock("41 00 BE 3E B8 13", 0x00)
        assertNotNull(parsed)
        assertEquals(
            setOf(1, 3, 4, 5, 6, 7, 11, 12, 13, 14, 15, 17, 19, 20, 21, 28, 31, 32),
            parsed!!.supportedPids
        )
        assertEquals(true, parsed.hasNextBlock)
    }

    @Test fun parsesDtcResponse() {
        val dtcs = ObdResponseParser.parseDtcResponse("43 01 01 00 00", 0x03, "stored")
        assertEquals("P0101", dtcs.first().code)
        assertEquals(1, dtcs.size)
    }

    @Test fun rejectsInvalidVinPayload() {
        assertNull(ObdResponseParser.parseVinReassembled("49 02 01 31 32 33"))
    }
}
