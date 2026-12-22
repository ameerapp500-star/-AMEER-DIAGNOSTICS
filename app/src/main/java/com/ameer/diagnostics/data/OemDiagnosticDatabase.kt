package com.ameer.diagnostics.data

import com.ameer.diagnostics.obd.DiagnosticModule
import java.util.Locale

enum class DiagnosticDataOrigin { SAE_GENERIC, OEM_OFFICIAL, OEM_LICENSED, SERVICE_BULLETIN, COMMUNITY_UNVERIFIED }
enum class DiagnosticEvidenceLevel { VERIFIED, REVIEW_REQUIRED, UNVERIFIED }

data class VehicleApplicability(
    val makes: Set<String>,
    val models: Set<String> = emptySet(),
    val yearFrom: Int? = null,
    val yearTo: Int? = null,
    val engines: Set<String> = emptySet()
) {
    fun matches(make: String?, model: String?, year: Int?, engine: String?): Boolean {
        if (make.isNullOrBlank() || makes.none { it.equals(make.trim(), true) }) return false
        if (models.isNotEmpty() && (model.isNullOrBlank() || models.none { it.equals(model.trim(), true) })) return false
        if (yearFrom != null && (year == null || year < yearFrom)) return false
        if (yearTo != null && (year == null || year > yearTo)) return false
        if (engines.isNotEmpty() && (engine.isNullOrBlank() || engines.none { it.equals(engine.trim(), true) })) return false
        return true
    }
}

data class OemDiagnosticRecord(
    val code: String,
    val module: DiagnosticModule,
    val title: String,
    val explanation: String,
    val origin: DiagnosticDataOrigin,
    val evidence: DiagnosticEvidenceLevel,
    val sourceName: String,
    val sourceUrl: String?,
    val licenseId: String?,
    val applicability: VehicleApplicability
) {
    init {
        require(code.matches(Regex("[PBCU][0-3][0-9A-Fa-f]{3}")))
        require(title.isNotBlank() && explanation.isNotBlank())
        require(sourceName.isNotBlank())
        require(sourceUrl == null || sourceUrl.startsWith("https://"))
        require(origin !in setOf(DiagnosticDataOrigin.OEM_OFFICIAL, DiagnosticDataOrigin.OEM_LICENSED) || !licenseId.isNullOrBlank())
        require(origin != DiagnosticDataOrigin.OEM_OFFICIAL || evidence == DiagnosticEvidenceLevel.VERIFIED)
    }
}

class OemDiagnosticDatabase(records: List<OemDiagnosticRecord> = emptyList()) {
    private val byCode = records.groupBy { it.code.uppercase(Locale.ROOT) }

    fun find(code: String, make: String?, model: String?, year: Int?, engine: String?): List<OemDiagnosticRecord> =
        byCode[code.trim().uppercase(Locale.ROOT)].orEmpty().filter {
            it.applicability.matches(make, model, year, engine)
        }

    fun all(): List<OemDiagnosticRecord> = byCode.values.flatten()
}
