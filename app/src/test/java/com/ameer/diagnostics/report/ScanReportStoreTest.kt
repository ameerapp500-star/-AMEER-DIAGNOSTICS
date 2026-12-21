package com.ameer.diagnostics.report

import com.ameer.diagnostics.obd.DecodedDtc
import com.ameer.diagnostics.obd.ScanSession
import com.ameer.diagnostics.obd.VehicleIdentity
import org.junit.Assert.*
import org.junit.Test
import java.nio.file.Files

class ScanReportStoreTest {
    private fun session(id: String) = ScanSession(
        id = id,
        startedAtEpochMs = 1_765_000_000_000,
        vehicle = VehicleIdentity(make = "Kia", model = "Optima", modelYear = 2019),
        adapterName = null,
        protocolName = "OBD-II",
        dtcs = listOf(DecodedDtc("P0300", "stored")),
        liveValues = emptyList(),
        warnings = emptyList()
    )

    @Test fun savesReadsListsAndDeletesReport() {
        val directory = Files.createTempDirectory("ameer-scan-reports").toFile()
        try {
            val store = ScanReportStore(directory)
            val saved = store.save(session("scan-001"))
            assertEquals("scan-001", saved.id)
            assertTrue(saved.sizeBytes > 0)
            assertTrue(store.read("scan-001")!!.contains("P0300"))
            assertEquals("scan-001", store.list().single().id)
            assertTrue(store.delete("scan-001"))
            assertNull(store.read("scan-001"))
            assertTrue(store.list().isEmpty())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun rejectsUnsafeReportIds() {
        val directory = Files.createTempDirectory("ameer-scan-reports").toFile()
        try {
            val store = ScanReportStore(directory)
            try {
                store.save(session("../outside"))
                fail("Unsafe id must be rejected")
            } catch (_: IllegalArgumentException) {
                // Expected.
            }
            assertTrue(directory.listFiles().orEmpty().isEmpty())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun savesReportUsingSelectedLanguage() {
        val directory = Files.createTempDirectory("ameer-scan-reports").toFile()
        try {
            val store = ScanReportStore(directory)
            store.save(session("scan-fr"), "fr")
            val report = store.read("scan-fr")!!
            assertTrue(report.contains("Rapport de diagnostic du véhicule"))
            assertTrue(report.contains("Codes défaut"))
        } finally {
            directory.deleteRecursively()
        }
    }

}
