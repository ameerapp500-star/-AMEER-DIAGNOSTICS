package com.ameer.diagnostics.catalog

import com.ameer.diagnostics.data.DtcCatalog

enum class KnowledgeResolution { OEM_PACK, PACK_GENERIC, LOCALIZED_GENERIC, ARABIC_LEGACY, CODE_ONLY }

data class ResolvedDtcKnowledge(
    val code:String,
    val title:String,
    val explanation:String,
    val safetyNote:String,
    val source:String,
    val resolution:KnowledgeResolution,
    val translationQuality:TranslationQuality
)

object DiagnosticKnowledgeResolver {
 fun resolve(
  code:String,
  languageTag:String,
  knowledgeStore:DiagnosticKnowledgeStore?=null,
  make:String?=null,
  model:String?=null,
  year:Int?=null,
  engineCode:String?=null
 ):ResolvedDtcKnowledge {
  val installed=knowledgeStore?.findApplicable(code,make,model,year,engineCode).orEmpty()
  val packed=installed.firstOrNull { it.kind != KnowledgeKind.GENERIC_SAE } ?: installed.firstOrNull()
  if(packed!=null) return fromEntry(packed,languageTag,
   if(packed.kind==KnowledgeKind.GENERIC_SAE) KnowledgeResolution.PACK_GENERIC else KnowledgeResolution.OEM_PACK)
  val localized=StarterDiagnosticCatalog.catalog.findCode(code)
  if(localized!=null) return fromEntry(localized,languageTag,KnowledgeResolution.LOCALIZED_GENERIC)
  val legacy=DtcCatalog.find(code)
  if(legacy!=null && languageTag.substringBefore('-').equals("ar",true)) return ResolvedDtcKnowledge(
   legacy.code,legacy.titleAr,legacy.explanationAr,legacy.cautionAr,
   "AMEER Arabic generic DTC starter catalog",KnowledgeResolution.ARABIC_LEGACY,TranslationQuality.DRAFT
  )
  return ResolvedDtcKnowledge(code.trim().uppercase(),code.trim().uppercase(),
   "No reviewed explanation is installed for this code in the selected language.",
   "Use vehicle-specific service information; do not infer a failed component from the code alone.",
   "No matching localized catalog record",KnowledgeResolution.CODE_ONLY,TranslationQuality.MISSING)
 }

 private fun fromEntry(entry:DiagnosticCodeEntry,languageTag:String,resolution:KnowledgeResolution)=ResolvedDtcKnowledge(
  entry.code,entry.title.resolve(languageTag),entry.explanation.resolve(languageTag),entry.safetyNote.resolve(languageTag),
  entry.sourceName,resolution,
  listOf(entry.title.quality(languageTag),entry.explanation.quality(languageTag)).maxBy { it.ordinal }
 )
}
