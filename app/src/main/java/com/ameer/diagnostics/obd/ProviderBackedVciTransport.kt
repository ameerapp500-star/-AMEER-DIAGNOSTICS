package com.ameer.diagnostics.obd

import java.nio.charset.StandardCharsets

/**
 * Bridges a vendor/provider driver into the existing ELM-style client boundary.
 * The bridge rejects every vehicle service outside the explicit read-only allowlist.
 */
class ProviderBackedVciTransport(
    private val provider: VciDriverProvider,
    private val descriptor: VciDescriptor
) : VCITransport {
    private var connected = false
    var connectionInfo: VciConnectionInfo? = null
        private set

    override val isConnected: Boolean get() = connected

    override suspend fun connect() {
        check(!connected) { "VCI is already connected" }
        check(provider.supports(descriptor)) { "No compatible driver for this VCI" }
        connectionInfo = provider.connect(descriptor)
        connected = true
    }

    override suspend fun disconnect() {
        if (connected) provider.disconnect()
        connected = false
        connectionInfo = null
    }

    override suspend fun write(command: String) {
        check(connected) { "VCI is not connected" }
        val normalized = command.trim().uppercase()
        require(normalized.isNotEmpty()) { "Empty VCI command" }
        require(isAllowedAdapterCommand(normalized) || isAllowedObdRequest(normalized)) {
            "Command is outside the read-only diagnostic allowlist"
        }
        provider.write(normalized.toByteArray(StandardCharsets.US_ASCII))
    }

    override suspend fun readResponse(timeoutMs: Long): String {
        check(connected) { "VCI is not connected" }
        require(timeoutMs in 1..60_000) { "Invalid response timeout" }
        return String(provider.read(timeoutMs), StandardCharsets.US_ASCII)
    }

    private fun isAllowedAdapterCommand(command: String): Boolean =
        command in setOf("ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP0", "ATDPN", "ATDP")

    private fun isAllowedObdRequest(command: String): Boolean {
        if (!command.matches(Regex("[0-9A-F]{2,6}"))) return false
        val service = command.take(2).toIntOrNull(16) ?: return false
        if (service !in setOf(0x01, 0x02, 0x03, 0x07, 0x09, 0x0A)) return false
        return when (service) {
            0x01, 0x09 -> command.length == 4
            0x02 -> command.length == 6
            0x03, 0x07, 0x0A -> command.length == 2
            else -> false
        }
    }
}
