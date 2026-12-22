package com.ameer.diagnostics.obd

/**
 * Hardware-neutral transport boundary. Implementations must follow the selected VCI vendor SDK/API.
 */
interface VCITransport {
    val isConnected: Boolean
    suspend fun connect()
    suspend fun disconnect()
    suspend fun write(command: String)
    suspend fun readResponse(timeoutMs: Long = 2_500): String
}
