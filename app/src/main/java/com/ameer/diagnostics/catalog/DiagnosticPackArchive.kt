package com.ameer.diagnostics.catalog

import java.io.File

data class PackArchiveImportResult(
    val accepted: Boolean,
    val metadata: DiagnosticPackMetadata? = null,
    val errors: List<String> = emptyList()
)

/** App-private persistent archive for validated diagnostic packs. */
class DiagnosticPackArchive(
    private val directory: File,
    private val store: DiagnosticKnowledgeStore
) {
    init {
        if (!directory.exists() && !directory.mkdirs()) {
            throw IllegalStateException("Unable to create diagnostic pack directory")
        }
        require(directory.isDirectory) { "Diagnostic pack path is not a directory" }
    }

    @Synchronized
    fun restore(): List<PackArchiveImportResult> {
        val files = directory.listFiles()?.filter { it.isFile && it.extension == "json" }.orEmpty()
        return files.map { file ->
            val parsed = DiagnosticPackReader.read(file.readText(Charsets.UTF_8))
            val pack = parsed.pack
            if (!parsed.accepted || pack == null) {
                PackArchiveImportResult(false, errors = parsed.errors)
            } else if (!store.install(pack)) {
                PackArchiveImportResult(false, errors = listOf("pack_version_not_newer"))
            } else {
                PackArchiveImportResult(true, pack.metadata)
            }
        }
    }

    @Synchronized
    fun importEnvelope(envelopeJson: String): PackArchiveImportResult {
        val parsed = DiagnosticPackReader.read(envelopeJson)
        val pack = parsed.pack ?: return PackArchiveImportResult(false, errors = parsed.errors)
        if (!parsed.accepted) return PackArchiveImportResult(false, errors = parsed.errors)
        val current = store.installedPacks().firstOrNull { it.packId == pack.metadata.packId }
        if (current != null && pack.metadata.version <= current.version) {
            return PackArchiveImportResult(false, errors = listOf("pack_version_not_newer"))
        }

        val target = File(directory, pack.metadata.packId + ".json")
        val temporary = File(directory, pack.metadata.packId + ".tmp")
        return try {
            temporary.writeText(envelopeJson, Charsets.UTF_8)
            if (!temporary.renameTo(target)) {
                temporary.copyTo(target, overwrite = true)
                if (!temporary.delete()) temporary.deleteOnExit()
            }
            if (!store.install(pack)) {
                return PackArchiveImportResult(false, errors = listOf("pack_version_not_newer"))
            }
            PackArchiveImportResult(true, pack.metadata)
        } catch (error: Exception) {
            runCatching { temporary.delete() }
            PackArchiveImportResult(false, errors = listOf("pack_storage_failed:" + error.javaClass.simpleName))
        }
    }

    @Synchronized
    fun remove(packId: String): Boolean {
        require(packId.matches(Regex("^[A-Za-z0-9._-]{3,80}$"))) { "Invalid pack id" }
        val removedFromStore = store.remove(packId)
        val file = File(directory, packId + ".json")
        val removedFromDisk = !file.exists() || file.delete()
        return removedFromStore || removedFromDisk
    }

    fun installed() = store.installedPacks()
}
