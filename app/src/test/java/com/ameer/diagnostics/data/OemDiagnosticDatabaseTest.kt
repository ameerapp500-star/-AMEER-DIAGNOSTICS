package com.ameer.diagnostics.data

import com.ameer.diagnostics.obd.DiagnosticModule
import org.junit.Assert.*
import org.junit.Test

class OemDiagnosticDatabaseTest {
    @Test fun filtersByExactVehicleApplicability() {
        val record = OemDiagnosticRecord(
            code = "P1234", module = DiagnosticModule.ENGINE, title = "Example",
            explanation = "Test-only record", origin = DiagnosticDataOrigin.COMMUNITY_UNVERIFIED,
            evidence = DiagnosticEvidenceLevel.UNVERIFIED, sourceName = "Test fixture",
            sourceUrl = "https://example.org/source", licenseId = null,
            applicability = VehicleApplicability(setOf("SAIPA"), setOf("Quick"), 2020, 2024)
        )
        val db = OemDiagnosticDatabase(listOf(record))
        assertEquals(1, db.find("p1234", "SAIPA", "Quick", 2022, null).size)
        assertTrue(db.find("P1234", "SAIPA", "Pride", 2022, null).isEmpty())
        assertTrue(db.find("P1234", "SAIPA", "Quick", 2018, null).isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun officialOemRecordRequiresLicense() {
        OemDiagnosticRecord(
            "P1234", DiagnosticModule.ENGINE, "x", "y",
            DiagnosticDataOrigin.OEM_OFFICIAL, DiagnosticEvidenceLevel.VERIFIED,
            "Official source", "https://example.org", null,
            VehicleApplicability(setOf("SAIPA"))
        )
    }
}
