package com.ameer.diagnostics.obd

import org.junit.Assert.*
import org.junit.Test

class VehicleMonitorParserTest {
    @Test fun parsesReadinessHeaderAndDtcCount() {
        val status = VehicleMonitorParser.parseReadiness("41 01 85 07 65 00")
        assertNotNull(status)
        assertTrue(status!!.malfunctionIndicatorOn)
        assertEquals(5, status.storedDtcCount)
        assertEquals(listOf(0x07, 0x65, 0x00), status.monitorBytes)
    }

    @Test fun parsesFreezeFrameRpm() {
        val value = VehicleMonitorParser.parseFreezeFramePid("42 0C 00 1A F8", 0x0C)
        assertEquals(1726.0, value!!.value!!.value, 0.001)
    }

    @Test fun rejectsWrongModeOrPid() {
        assertNull(VehicleMonitorParser.parseFreezeFramePid("41 02 0C 00 00", 0x0C))
        assertNull(VehicleMonitorParser.parseFreezeFramePid("42 0D 00 00", 0x0C))
    }
}
