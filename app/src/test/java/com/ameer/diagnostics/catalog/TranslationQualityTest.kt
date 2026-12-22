package com.ameer.diagnostics.catalog
import org.junit.Assert.*
import org.junit.Test
class TranslationQualityTest {
 @Test fun suppliedTranslationIsDraftUnlessExplicitlyReviewed(){val t=LocalizedText(mapOf("en" to "Fault","ar" to "عطل"),"Fault");assertEquals(TranslationQuality.DRAFT,t.quality("ar"));assertEquals(TranslationQuality.ENGLISH_FALLBACK,t.quality("fr"))}
 @Test fun reviewedLocaleIsExplicit(){val t=LocalizedText(mapOf("en" to "Fault","ar" to "عطل"),"Fault",setOf("ar"));assertEquals(TranslationQuality.REVIEWED,t.quality("ar"))}
 @Test fun missingTextIsNotInvented(){val t=LocalizedText(emptyMap(),"");assertEquals(TranslationQuality.MISSING,t.quality("fr"));assertEquals("",t.resolve("fr"))}
}
