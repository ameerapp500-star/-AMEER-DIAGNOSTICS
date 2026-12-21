package com.ameer.diagnostics.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ObdResponseParserTest {
    @Test fun parsesSupportedPids() {
        val parsed = ObdResponseParser.parseSupportedPidBlock("41 00 BE 3E B8 13", 0x00)
        assertNotNull(parsed)
        assertEquals(setOf(0x01, 0x03, 0x04, 0x05, 0x06, 0x07, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F, 0x10, 0x11, 0x13, 0x15, 0x20), parsed!!.supportedPids)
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
