package com.ameer.diagnostics.catalog
import org.junit.Assert.*
import org.junit.Test
class DiagnosticKnowledgeResolverTest {
 @Test fun usesTranslatedGenericRecordWhenAvailable(){val r=DiagnosticKnowledgeResolver.resolve("P0300","ar");assertEquals(KnowledgeResolution.LOCALIZED_GENERIC,r.resolution);assertTrue(r.title.contains("اختلال"))}
 @Test fun usesExistingArabicCatalogForOtherArabicCodes(){val r=DiagnosticKnowledgeResolver.resolve("P0171","ar");assertEquals(KnowledgeResolution.ARABIC_LEGACY,r.resolution);assertTrue(r.title.isNotBlank())}
 @Test fun doesNotInventMissingLanguageTranslation(){val r=DiagnosticKnowledgeResolver.resolve("P0171","fr");assertEquals(KnowledgeResolution.CODE_ONLY,r.resolution);assertTrue(r.explanation.contains("No reviewed explanation"))}
}
