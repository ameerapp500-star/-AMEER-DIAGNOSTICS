package com.ameer.diagnostics.obd

/**
 * Conservative ELM-style client exposing read-only OBD services only.
 * Adapter-specific framing and multi-frame handling must be validated before vehicle use.
 */
class Elm327Client(private val transport: VCITransport) {
    suspend fun initialize(): List<String> {
        check(transport.isConnected) { "VCI is not connected" }
        return listOf("ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP0").map { command ->
            transport.write(command)
            transport.readResponse()
        }
    }

    suspend fun requestReadOnly(mode: Int, pid: Int? = null): String {
        require(mode in setOf(0x01, 0x02, 0x03, 0x07, 0x09, 0x0A)) {
            "Unsupported or non-read-only OBD service"
        }
        if (mode == 0x01 || mode == 0x02 || mode == 0x09) require(pid in 0x00..0xFF)
        check(transport.isConnected) { "VCI is not connected" }
        val command = if (pid == null) "%02X".format(mode) else "%02X%02X".format(mode, pid)
        transport.write(command)
        return transport.readResponse()
    }

    /** Reads the adapter's negotiated protocol; null means the adapter did not provide a parseable value. */
    suspend fun detectProtocol(): Elm327ProtocolInfo? {
        check(transport.isConnected) { "VCI is not connected" }
        transport.write("ATDPN")
        return Elm327ProtocolParser.parseProtocolNumber(transport.readResponse())
    }

    suspend fun requestFreezeFrame(pid: Int, frameNumber: Int = 0): String {
        require(pid in 0x00..0xFF)
        require(frameNumber in 0x00..0xFF)
        check(transport.isConnected) { "VCI is not connected" }
        transport.write("02%02X%02X".format(pid, frameNumber))
        return transport.readResponse()
    }

    suspend fun readSupportedPids(): String = requestReadOnly(0x01, 0x00)
    suspend fun readStoredDtc(): String = requestReadOnly(0x03)
    suspend fun readPendingDtc(): String = requestReadOnly(0x07)
    suspend fun readPermanentDtc(): String = requestReadOnly(0x0A)
    suspend fun readVin(): String = requestReadOnly(0x09, 0x02)
}
