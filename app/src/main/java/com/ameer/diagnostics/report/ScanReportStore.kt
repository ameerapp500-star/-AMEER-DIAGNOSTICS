package com.ameer.diagnostics.report

import com.ameer.diagnostics.obd.ScanSession
import java.io.File

data class SavedScanReport(
    val id: String,
    val modifiedAtEpochMs: Long,
    val sizeBytes: Long
)

/** Private app-storage archive for reports created from actual received scan data. */
class ScanReportStore(private val directory: File) {
    init {
        if (!directory.exists() && !directory.mkdirs()) {
            throw IllegalStateException("Unable to create scan report directory")
        }
        require(directory.isDirectory) { "Report path is not a directory" }
    }

    fun save(session: ScanSession, languageTag: String = "ar"): SavedScanReport {
        val id = safeId(session.id)
        val target = File(directory, "$id.txt")
        val temporary = File(directory, "$id.tmp")
        temporary.writeText(ScanReportBuilder.toText(session, languageTag), Charsets.UTF_8)
        if (!temporary.renameTo(target)) {
            temporary.copyTo(target, overwrite = true)
            if (!temporary.delete()) temporary.deleteOnExit()
        }
        return target.toSavedReport(id)
    }

    fun list(): List<SavedScanReport> =
        directory.listFiles()
            ?.filter { it.isFile && it.extension == "txt" && isSafeId(it.nameWithoutExtension) }
            ?.sortedByDescending { it.lastModified() }
            ?.map { it.toSavedReport(it.nameWithoutExtension) }
            ?: emptyList()

    fun read(id: String): String? {
        val file = reportFile(id)
        return file.takeIf { it.isFile }?.readText(Charsets.UTF_8)
    }

    fun delete(id: String): Boolean {
        val file = reportFile(id)
        return !file.exists() || file.delete()
    }

    private fun reportFile(id: String): File = File(directory, "${safeId(id)}.txt")

    private fun safeId(id: String): String {
        require(isSafeId(id)) { "Invalid report id" }
        return id
    }

    private fun isSafeId(id: String): Boolean = id.matches(Regex("[A-Za-z0-9_-]{1,64}"))

    private fun File.toSavedReport(id: String) =
        SavedScanReport(id, lastModified(), length())
}
