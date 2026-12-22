package com.ameer.diagnostics.catalog
import org.junit.Assert.*
import org.junit.Test
class DiagnosticKnowledgeResolverPackTest {
 private fun item(kind:KnowledgeKind,make:String?=null,model:String?=null)=DiagnosticCodeEntry(
  "P0300","POWERTRAIN",LocalizedText(mapOf("en" to if(kind==KnowledgeKind.GENERIC_SAE) "Generic title" else "OEM title"),"Fallback"),
  LocalizedText(mapOf("en" to if(kind==KnowledgeKind.GENERIC_SAE) "Generic explanation" else "OEM explanation"),"Fallback"),
  emptyList(),LocalizedText(mapOf("en" to "Follow service information"),"Follow service information"),
  kind,EvidenceLevel.PUBLISHED_REFERENCE,"Test source",manufacturer=make,models=model?.let{setOf(it)}?:emptySet()
 )
 @Test fun resolverPrefersMatchingOemRecordOverGeneric(){
  val store=DiagnosticKnowledgeStore()
  store.install(DiagnosticPack(DiagnosticPackMetadata("test.pack",1,"Test","Publisher",null,"test",null),
   listOf(item(KnowledgeKind.GENERIC_SAE),item(KnowledgeKind.MANUFACTURER,"Kia","Optima")),"c".repeat(64)))
  val resolved=DiagnosticKnowledgeResolver.resolve("P0300","en",store,"Kia","Optima",2019,null)
  assertEquals(KnowledgeResolution.OEM_PACK,resolved.resolution)
  assertEquals("OEM title",resolved.title)
 }
 @Test fun resolverDoesNotShowOtherManufacturersOemRecord(){
  val store=DiagnosticKnowledgeStore()
  store.install(DiagnosticPack(DiagnosticPackMetadata("test.pack",1,"Test","Publisher",null,"test",null),
   listOf(item(KnowledgeKind.MANUFACTURER,"Kia","Optima")),"d".repeat(64)))
  val resolved=DiagnosticKnowledgeResolver.resolve("P0300","en",store,"Hyundai","Sonata",2019,null)
  assertEquals(KnowledgeResolution.LOCALIZED_GENERIC,resolved.resolution)
 }
}
