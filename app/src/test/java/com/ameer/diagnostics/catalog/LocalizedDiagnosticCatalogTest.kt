package com.ameer.diagnostics.catalog

import org.junit.Assert.*
import org.junit.Test

class LocalizedDiagnosticCatalogTest {
    @Test fun resolvesLocalesAndFallback() {
        val entry = StarterDiagnosticCatalog.catalog.findCode(" p0300 ")
        assertNotNull(entry)
        assertTrue(entry!!.title.resolve("ar").contains("اختلال"))
        assertTrue(entry.title.resolve("en-US").contains("Random"))
        assertEquals(entry.title.englishFallback, entry.title.resolve("xx"))
    }
    @Test fun searchesTranslatedTextAndCodes() {
        assertEquals("P0300", StarterDiagnosticCatalog.catalog.search("اختلال", "ar").single().code)
        assertEquals("P0420", StarterDiagnosticCatalog.catalog.search("P0420", "de").single().code)
    }
    @Test fun genericRecordsAreNotClaimedAsOem() {
        assertTrue(StarterDiagnosticCatalog.catalog.allCodes().all {
            it.kind == KnowledgeKind.GENERIC_SAE && it.manufacturer == null
        })
        assertTrue(StarterDiagnosticCatalog.catalog.manufacturerCodes("Kia").isEmpty())
    }
}
