package com.ameer.diagnostics.catalog

import com.ameer.diagnostics.data.DtcCatalog

enum class KnowledgeResolution { LOCALIZED_GENERIC, ARABIC_LEGACY, CODE_ONLY }

data class ResolvedDtcKnowledge(
    val code:String,
    val title:String,
    val explanation:String,
    val safetyNote:String,
    val source:String,
    val resolution:KnowledgeResolution,
    val translationQuality:TranslationQuality
)

/** Selects only information that actually exists in a reviewed/local data source. */
object DiagnosticKnowledgeResolver {
 fun resolve(code:String,languageTag:String):ResolvedDtcKnowledge {
  val localized=StarterDiagnosticCatalog.catalog.findCode(code)
  if(localized!=null) return ResolvedDtcKnowledge(
   localized.code,localized.title.resolve(languageTag),localized.explanation.resolve(languageTag),
   localized.safetyNote.resolve(languageTag),localized.sourceName,KnowledgeResolution.LOCALIZED_GENERIC,
   listOf(localized.title.quality(languageTag),localized.explanation.quality(languageTag)).minBy { it.ordinal }
  )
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
}
