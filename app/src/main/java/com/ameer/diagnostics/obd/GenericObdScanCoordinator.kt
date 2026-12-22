package com.ameer.diagnostics.obd

import kotlinx.coroutines.CancellationException
import java.util.UUID

data class GenericObdScanResult(
    val session: ScanSession,
    val negotiatedProtocol: Elm327ProtocolInfo?,
    val supportedPids: Set<Int>,
    val readiness: ReadinessStatus?
)

/**
 * Executes a conservative generic OBD-II scan through a connected ELM-compatible
 * transport. It scans only standardized services and PIDs explicitly advertised
 * by the vehicle. Enhanced ECU modules are intentionally outside this coordinator.
 */
class GenericObdScanCoordinator(private val client: Elm327Client) {
    suspend fun scan(
        vehicle: VehicleIdentity = VehicleIdentity(),
        adapterName: String? = null
    ): GenericObdScanResult {
        val warnings = mutableListOf<String>()
        val liveValues = mutableListOf<DecodedValue>()
        val dtcs = mutableListOf<DecodedDtc>()

        client.initialize()
        val protocol = safeRead("protocol detection", warnings) { client.detectProtocol() }

        val supportedPids = linkedSetOf<Int>()
        var basePid = 0x00
        for (blockIndex in 0 until 8) {
            val response = safeRead("supported PID block %02X".format(basePid), warnings) {
                client.requestReadOnly(0x01, basePid)
            } ?: break
            val block = runCatching {
                ObdResponseParser.parseSupportedPidBlock(response, basePid)
            }.getOrNull()
            if (block == null) {
                warnings += "Could not parse supported PID block %02X".format(basePid)
                break
            }
            supportedPids += block.supportedPids
            val next = ObdResponseParser.nextSupportedPidBase(block) ?: break
            basePid = next
        }

        ObdPidCatalog.scanPlan(supportedPids).forEach { definition ->
            val response = safeRead("PID %02X".format(definition.pid), warnings) {
                client.requestReadOnly(0x01, definition.pid)
            } ?: return@forEach
            ObdLiveDataParser.parsePidResponse(response, definition.pid)?.let(liveValues::add)
                ?: warnings.add("PID %02X was advertised but its response could not be decoded".format(definition.pid))
        }

        val readiness = safeRead("readiness status", warnings) {
            client.requestReadOnly(0x01, 0x01)
        }?.let(VehicleMonitorParser::parseReadiness)
        if (readiness == null) warnings += "Readiness monitor status is unavailable or unsupported"

        listOf(
            Triple(0x03, "Stored", "stored DTCs"),
            Triple(0x07, "Pending", "pending DTCs"),
            Triple(0x0A, "Permanent", "permanent DTCs")
        ).forEach { (mode, status, label) ->
            val response = safeRead(label, warnings) { client.requestReadOnly(mode) }
            if (response != null) dtcs += ObdResponseParser.parseDtcResponse(response, mode, status)
        }

        val detectedVin = if (vehicle.vin.isNullOrBlank()) {
            safeRead("VIN", warnings) { client.readVin() }?.let(ObdResponseParser::parseVinReassembled)
        } else null
        val resolvedVehicle = if (vehicle.vin.isNullOrBlank() && detectedVin != null) {
            vehicle.copy(vin = detectedVin)
        } else vehicle

        val session = ScanSession(
            id = UUID.randomUUID().toString(),
            startedAtEpochMs = System.currentTimeMillis(),
            vehicle = resolvedVehicle,
            adapterName = adapterName,
            protocolName = protocol?.displayName,
            dtcs = dtcs.distinctBy { it.code to it.status },
            liveValues = liveValues.distinctBy { it.pid },
            warnings = warnings.distinct(),
            readiness = readiness,
            supportedPids = supportedPids
        )
        return GenericObdScanResult(session, protocol, supportedPids, readiness)
    }

    private suspend fun <T> safeRead(
        label: String,
        warnings: MutableList<String>,
        operation: suspend () -> T
    ): T? = try {
        operation()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        warnings += "$label: ${error.message ?: error::class.java.simpleName}"
        null
    }
}
