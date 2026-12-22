package com.ameer.diagnostics.obd

import org.junit.Assert.assertEquals
import org.junit.Test

class ObdPidCatalogTest {
    @Test fun buildsOnlyAdvertisedAndKnownGenericPidPlan() {
        val plan = ObdPidCatalog.scanPlan(setOf(0x0D, 0x0C, 0x99, 0x05))
        assertEquals(listOf(0x05, 0x0C, 0x0D), plan.map { it.pid })
        assertEquals(listOf("0105", "010C", "010D"), plan.map { it.request })
    }

    @Test fun reportsRequiredPayloadLength() {
        assertEquals(2, ObdPidCatalog.supported[0x0C]!!.dataBytes)
        assertEquals(1, ObdPidCatalog.supported[0x0D]!!.dataBytes)
    }
}
