package com.ameer.diagnostics.catalog
import org.junit.Assert.*
import org.junit.Test
class DiagnosticKnowledgeStoreTest {
 private fun entry(kind:KnowledgeKind,make:String?=null,models:Set<String> = emptySet(),years:IntRange?=null)=DiagnosticCodeEntry("P0300","POWERTRAIN",LocalizedText(mapOf("en" to "Title"),"Title"),LocalizedText(mapOf("en" to "Text"),"Text"),emptyList(),LocalizedText(emptyMap(),""),kind,EvidenceLevel.PUBLISHED_REFERENCE,"Public source",manufacturer=make,models=models,modelYears=years)
 @Test fun versionUpgradeOnly(){val meta=DiagnosticPackMetadata("test.pack",1,"Pack","Publisher",null,"link-only",null);val p=DiagnosticPack(meta,listOf(entry(KnowledgeKind.GENERIC_SAE)),"a".repeat(64));val s=DiagnosticKnowledgeStore();assertTrue(s.install(p));assertFalse(s.install(p));assertTrue(s.install(p.copy(metadata=meta.copy(version=2))))}
 @Test fun oemRequiresMatchingVehicleWhenApplicabilityProvided(){val s=DiagnosticKnowledgeStore();val p=DiagnosticPack(DiagnosticPackMetadata("test.pack",1,"Pack","Publisher",null,"test",null),listOf(entry(KnowledgeKind.GENERIC_SAE),entry(KnowledgeKind.MANUFACTURER,"Kia",setOf("Optima"),2018..2020)),"b".repeat(64));s.install(p);assertEquals(2,s.findApplicable("P0300","Kia","Optima",2019,null).size);assertEquals(1,s.findApplicable("P0300","Hyundai","Sonata",2019,null).size);assertEquals(1,s.findApplicable("P0300","Kia","Optima",null,null).size)}
 @Test fun localizedTextDoesNotInventMissingTranslation(){val t=LocalizedText(mapOf("ar" to "شرح"),"");assertEquals("شرح",t.resolve("ar"));assertEquals("",t.resolve("fr"))}
}
