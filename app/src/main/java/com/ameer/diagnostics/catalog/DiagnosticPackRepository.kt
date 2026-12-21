package com.ameer.diagnostics.catalog

import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Locale

data class DiagnosticPackMetadata(val packId:String,val version:Int,val displayName:String,val publisher:String,val publishedAt:String?,val sourceLicense:String,val sourceUrl:String?)
data class DiagnosticPack(val metadata:DiagnosticPackMetadata,val records:List<DiagnosticCodeEntry>,val checksumSha256:String)
data class PackLoadResult(val pack:DiagnosticPack?,val errors:List<String>,val warnings:List<String>) { val accepted get()=pack!=null && errors.isEmpty() }

/** Checksum validates transfer integrity only; production also needs trusted publisher signatures. */
object DiagnosticPackReader {
 fun sha256(value:String):String=MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8)).joinToString(""){"%02x".format(it)}
 fun read(envelopeJson:String):PackLoadResult {
  val errors=mutableListOf<String>()
  return try {
   if(envelopeJson.length>5_500_000) return PackLoadResult(null,listOf("envelope_too_large"),emptyList())
   val envelope=JSONObject(envelopeJson); val content=envelope.optString("content"); val expected=envelope.optString("sha256").lowercase(Locale.ROOT)
   if(content.isBlank()) errors+="content_missing"
   if(!expected.matches(Regex("^[a-f0-9]{64}$"))) errors+="checksum_format_invalid"
   val actual=sha256(content)
   if(expected.isNotBlank() && expected!=actual) errors+="checksum_mismatch"
   if(errors.isNotEmpty()) return PackLoadResult(null,errors,emptyList())
   val root=JSONObject(content); val m=root.getJSONObject("metadata")
   val meta=DiagnosticPackMetadata(m.getString("packId").trim(),m.getInt("version"),m.getString("displayName").trim(),m.getString("publisher").trim(),m.optString("publishedAt").takeIf{it.isNotBlank()},m.getString("sourceLicense").trim(),m.optString("sourceUrl").takeIf{it.isNotBlank()})
   if(!meta.packId.matches(Regex("^[A-Za-z0-9._-]{3,80}$"))) errors+="pack_id_invalid"
   if(meta.version<1) errors+="pack_version_invalid"
   if(meta.displayName.isBlank()||meta.publisher.isBlank()) errors+="pack_metadata_incomplete"
   if(meta.sourceLicense.isBlank()) errors+="license_missing"
   if(meta.sourceUrl!=null&&!meta.sourceUrl.startsWith("https://")) errors+="source_url_must_be_https"
   val records=mutableListOf<DiagnosticCodeEntry>(); val seen=mutableSetOf<String>()
   val array=root.optJSONArray("records")?:JSONArray()
   for(n in 0 until array.length()) {
    val o=array.optJSONObject(n)
    if(o==null){errors+="record_${n}_invalid";continue}
    val code=o.optString("code").trim().uppercase(Locale.ROOT)
    if(!code.matches(Regex("^[PBCU][0-3][0-9A-F]{3}$"))){errors+="record_${n}_code_invalid";continue}
    val kind=runCatching{KnowledgeKind.valueOf(o.optString("kind","GENERIC_SAE"))}.getOrElse{errors+="record_${n}_kind_invalid";KnowledgeKind.GENERIC_SAE}
    val make=o.optString("manufacturer").takeIf{it.isNotBlank()}
    if(kind!=KnowledgeKind.GENERIC_SAE&&make==null){errors+="record_${n}_manufacturer_missing";continue}
    if(kind==KnowledgeKind.GENERIC_SAE&&make!=null){errors+="record_${n}_generic_must_not_name_manufacturer";continue}
    val rawSourceUrl=o.optString("sourceUrl")
    if(rawSourceUrl.isNotBlank()&&!rawSourceUrl.startsWith("https://")){errors+="record_${n}_source_url_must_be_https";continue}
    val source=o.optString("sourceName").trim()
    if(source.isBlank()){errors+="record_${n}_source_missing";continue}
    val evidence=runCatching{EvidenceLevel.valueOf(o.optString("evidence","UNKNOWN"))}.getOrElse{errors+="record_${n}_evidence_invalid";EvidenceLevel.UNKNOWN}
    val title=localized(o.optJSONObject("title")); val explanation=localized(o.optJSONObject("explanation")); val safety=localized(o.optJSONObject("safetyNote"))
    if(title.englishFallback.isBlank()||explanation.englishFallback.isBlank()){errors+="record_${n}_text_missing";continue}
    val years=o.optJSONObject("modelYears")?.let{y-> val from=y.optInt("from",-1);val to=y.optInt("to",-1);if(from in 1886..2200&&to in from..2200) from..to else {errors+="record_${n}_year_range_invalid";null}}
    val causes=(o.optJSONArray("causes")?:JSONArray()).let{a->(0 until a.length()).mapNotNull{a.optJSONObject(it)}.map(::localized).filter{it.englishFallback.isNotBlank()}}
    val models=o.optJSONArray("models").asStrings(); val engines=o.optJSONArray("engineCodes").asStrings()
    val entry=DiagnosticCodeEntry(code,o.optString("system","POWERTRAIN"),title,explanation,causes,safety,kind,evidence,source,o.optString("sourceUrl").takeIf{it.startsWith("https://")},make,models,years,engines)
    val identity=listOf(code,kind.name,make.orEmpty(),models.sorted().joinToString(),years?.toString().orEmpty()).joinToString("|")
    if(!seen.add(identity)) errors+="record_${n}_duplicate" else records+=entry
   }
   if(records.isEmpty()) errors+="pack_has_no_valid_records"
   if(errors.isNotEmpty()) PackLoadResult(null,errors,emptyList()) else PackLoadResult(DiagnosticPack(meta,records,actual),emptyList(),emptyList())
  } catch(e:Exception) { PackLoadResult(null,listOf("json_invalid:${e.javaClass.simpleName}"),emptyList()) }
 }
 private fun localized(o:JSONObject?):LocalizedText {
  val values=mutableMapOf<String,String>()
  if(o!=null){val keys=o.keys();while(keys.hasNext()){val k=keys.next();if(k=="_reviewed")continue;val v=o.optString(k).trim();if(v.isNotBlank())values[k.lowercase(Locale.ROOT)]=v}}
  val reviewed=(o?.optJSONArray("_reviewed")?.let { a -> (0 until a.length()).map { a.optString(it).lowercase(Locale.ROOT) }.toSet() } ?: emptySet())
  return LocalizedText(values,values["en"].orEmpty(),reviewed)
 }
 private fun JSONArray?.asStrings():Set<String> = if(this==null) emptySet() else (0 until length()).map{optString(it).trim()}.filter{it.isNotBlank()}.toSet()
}

class DiagnosticKnowledgeStore {
 private val packs=linkedMapOf<String,DiagnosticPack>()
 @Synchronized fun install(pack:DiagnosticPack):Boolean {
  val old=packs[pack.metadata.packId]
  if(old!=null&&pack.metadata.version<=old.metadata.version)return false
  packs[pack.metadata.packId]=pack;return true
 }
 @Synchronized fun remove(packId:String)=packs.remove(packId)!=null
 @Synchronized fun installedPacks()=packs.values.map{it.metadata}.sortedBy{it.packId}
 @Synchronized fun allRecords()=packs.values.flatMap{it.records}
 @Synchronized fun findApplicable(code:String,make:String?,model:String?,year:Int?,engineCode:String?):List<DiagnosticCodeEntry> =
  allRecords().filter{it.code.equals(code.trim(),true)}.filter{e->
   if(e.kind==KnowledgeKind.GENERIC_SAE) true else e.manufacturer.equals(make,true)&&
    (e.models.isEmpty()||(model!=null&&e.models.any{it.equals(model,true)}))&&
    (e.modelYears==null||(year!=null&&year in e.modelYears))&&
    (e.engineCodes.isEmpty()||(engineCode!=null&&e.engineCodes.any{it.equals(engineCode,true)}))
  }.sortedWith(compareBy<DiagnosticCodeEntry>{it.kind==KnowledgeKind.GENERIC_SAE}.thenByDescending { when(it.evidence) { EvidenceLevel.VERIFIED -> 4; EvidenceLevel.PUBLISHED_REFERENCE -> 3; EvidenceLevel.COMMUNITY -> 2; EvidenceLevel.UNKNOWN -> 1 } })
}
