package com.ameer.diagnostics.report

import com.ameer.diagnostics.obd.DecodedDtc
import com.ameer.diagnostics.obd.DecodedValue
import com.ameer.diagnostics.obd.ScanSession
import com.ameer.diagnostics.obd.VehicleIdentity
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanReportBuilderTest {
    private fun sampleSession() = ScanSession(
        id = "test-1",
        startedAtEpochMs = 0,
        vehicle = VehicleIdentity(vin = "1HGCM82633A004352", make = "Honda", model = "Accord"),
        adapterName = null,
        protocolName = "ISO 15765-4 CAN",
        dtcs = listOf(DecodedDtc("P0300", "stored")),
        liveValues = listOf(DecodedValue("010C", "سرعة دوران المحرك", 850.0, "RPM")),
        warnings = emptyList()
    )

    @Test fun includesArabicVehicleAndSafetyNote() {
        val report = ScanReportBuilder.toArabicText(sampleSession())
        assertTrue(report.contains("1HGCM82633A004352"))
        assertTrue(report.contains("لا يثبت وحده تلف أي قطعة"))
        assertTrue(report.contains("سرعة دوران المحرك"))
    }

    @Test fun generatesEnglishAndChineseReports() {
        val english = ScanReportBuilder.toText(sampleSession(), "en")
        val chinese = ScanReportBuilder.toText(sampleSession(), "zh-CN")
        assertTrue(english.contains("Vehicle Diagnostic Report"))
        assertTrue(english.contains("Engine RPM"))
        assertTrue(english.contains("Stored"))
        assertTrue(chinese.contains("车辆诊断报告"))
        assertTrue(chinese.contains("发动机转速"))
        assertTrue(chinese.contains("已存储"))
        val hindi = ScanReportBuilder.toText(sampleSession(), "hi")
        assertTrue(hindi.contains("वाहन निदान रिपोर्ट"))
        assertTrue(hindi.contains("इंजन RPM"))
    }

    @Test fun unsupportedReportLanguageFallsBackToEnglish() {
        assertTrue(ScanReportBuilder.toText(sampleSession(), "xx").contains("Vehicle Diagnostic Report"))
    }
}
