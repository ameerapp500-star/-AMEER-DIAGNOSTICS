package com.ameer.diagnostics.obd

import org.junit.Assert.*
import org.junit.Test

class ObdLiveDataParserTest {
    @Test fun parsesCommonLivePids() {
        assertEquals(90.0, ObdLiveDataParser.parsePidResponse("41 05 82", 0x05)!!.value, 0.001)
        assertEquals(42.0, ObdLiveDataParser.parsePidResponse("41 0D 2A", 0x0D)!!.value, 0.001)
        assertEquals(50.196, ObdLiveDataParser.parsePidResponse("41 11 80", 0x11)!!.value, 0.001)
        assertEquals(1.0, ObdLiveDataParser.parsePidResponse("41 0B 01", 0x0B)!!.value, 0.001)
    }

    @Test fun parsesTwoBytePids() {
        assertEquals(1726.0, ObdLiveDataParser.parsePidResponse("41 0C 1A F8", 0x0C)!!.value, 0.001)
        assertEquals(10.0, ObdLiveDataParser.parsePidResponse("41 10 03 E8", 0x10)!!.value, 0.001)
        assertEquals(13.0, ObdLiveDataParser.parsePidResponse("41 42 32 C8", 0x42)!!.value, 0.001)
    }

    @Test fun rejectsWrongPidAndIncompleteFrames() {
        assertNull(ObdLiveDataParser.parsePidResponse("41 0D 20", 0x0C))
        assertNull(ObdLiveDataParser.parsePidResponse("41 0C", 0x0C))
    }
}
