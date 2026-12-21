package com.ameer.diagnostics.report

import com.ameer.diagnostics.obd.ScanSession
import com.ameer.diagnostics.obd.VehicleIdentity
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanReportBuilderTest {
    @Test fun includesVehicleAndSafetyNote() {
        val report = ScanReportBuilder.toArabicText(
            ScanSession(
                id = "test-1",
                startedAtEpochMs = 0,
                vehicle = VehicleIdentity(vin = "1HGCM82633A004352", make = "Honda", model = "Accord"),
                adapterName = null,
                protocolName = "ISO 15765-4 CAN",
                dtcs = emptyList(),
                liveValues = emptyList(),
                warnings = emptyList()
            )
        )
        assertTrue(report.contains("1HGCM82633A004352"))
        assertTrue(report.contains("لا يثبت وحده تلف أي قطعة"))
    }
}
