package com.ameer.diagnostics.catalog

import org.junit.Assert.*
import org.junit.Test
import java.nio.file.Files

class DiagnosticPackArchiveTest {
    @Test fun restoresEmptyPrivateArchiveAndListsNoPacks() {
        val directory = Files.createTempDirectory("ameer-packs").toFile()
        try {
            val store = DiagnosticKnowledgeStore()
            val archive = DiagnosticPackArchive(directory, store)
            assertTrue(archive.restore().isEmpty())
            assertTrue(archive.installed().isEmpty())
            assertTrue(directory.isDirectory)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun rejectsUnsafePackIdsBeforeFileAccess() {
        val directory = Files.createTempDirectory("ameer-packs").toFile()
        try {
            val archive = DiagnosticPackArchive(directory, DiagnosticKnowledgeStore())
            try {
                archive.remove("../outside")
                fail("Unsafe pack id must be rejected")
            } catch (_: IllegalArgumentException) {
                // Expected.
            }
            assertTrue(directory.listFiles().orEmpty().isEmpty())
        } finally {
            directory.deleteRecursively()
        }
    }
}
