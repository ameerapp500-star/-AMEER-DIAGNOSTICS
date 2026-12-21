package com.ameer.diagnostics.obd

/**
 * Safe UDS request/response primitives.
 *
 * This is a protocol-domain layer only: it does not open a diagnostic session,
 * bypass a gateway, perform security access, or send requests to a vehicle.
 * A real transport must provide validated ISO-TP/CAN or DoIP framing first.
 */
object UdsReadOnlyProtocol {
    const val SERVICE_READ_DATA_BY_IDENTIFIER = 0x22
    const val SERVICE_READ_DTC_INFORMATION = 0x19
    const val POSITIVE_RESPONSE_OFFSET = 0x40

    data class Did(val value: Int) {
        init { require(value in 0x0000..0xFFFF) }
        fun bytes(): List<Int> = listOf((value ushr 8) and 0xFF, value and 0xFF)
    }

    /** UDS 0x22: read-only ReadDataByIdentifier request. */
    fun readDataByIdentifier(dids: List<Did>): List<Int> {
        require(dids.isNotEmpty() && dids.size <= 32)
        return listOf(SERVICE_READ_DATA_BY_IDENTIFIER) + dids.flatMap { it.bytes() }
    }

    /**
     * UDS 0x19 subfunction 0x02: report DTCs by status mask.
     * This only requests data; it does not clear or alter diagnostic state.
     */
    fun reportDtcsByStatusMask(statusMask: Int = 0xFF): List<Int> {
        require(statusMask in 0..0xFF)
        return listOf(SERVICE_READ_DTC_INFORMATION, 0x02, statusMask)
    }

    /** UDS 0x19 subfunction 0x0A: report supported DTCs, if ECU implements it. */
    fun reportSupportedDtcs(statusMask: Int = 0xFF): List<Int> {
        require(statusMask in 0..0xFF)
        return listOf(SERVICE_READ_DTC_INFORMATION, 0x0A, statusMask)
    }

    fun classifyResponse(payload: List<Int>, requestService: Int): UdsResponse {
        if (payload.isEmpty() || payload.any { it !in 0..255 }) return UdsResponse.Malformed
        return when (payload[0]) {
            requestService + POSITIVE_RESPONSE_OFFSET -> UdsResponse.Positive(payload.drop(1))
            0x7F -> if (payload.size >= 3 && payload[1] == requestService)
                UdsResponse.Negative(payload[2])
            else UdsResponse.Malformed
            else -> UdsResponse.UnexpectedService(payload[0])
        }
    }
}

sealed interface UdsResponse {
    data class Positive(val data: List<Int>) : UdsResponse
    data class Negative(val nrc: Int) : UdsResponse
    data class UnexpectedService(val service: Int) : UdsResponse
    data object Malformed : UdsResponse
}

/** ISO-TP flow-control bytes to be consumed by a transport that supports CAN transmission. */
data class IsoTpFlowControl(
    val blockSize: Int = 0,
    val separationTimeMs: Int = 0,
    val waitFrameLimit: Int = 3
) {
    init {
        require(blockSize in 0..255)
        require(separationTimeMs in 0..127 || separationTimeMs in 0xF1..0xF9)
        require(waitFrameLimit in 0..10)
    }

    fun frame(): List<Int> = listOf(0x30, blockSize, separationTimeMs)
}

/**
 * Splits a UDS payload into ISO-TP CAN data frames.
 * The caller/VCI must send the first frame, wait for flow-control frames,
 * then pace consecutive frames according to the received flow-control.
 */
object IsoTpFrameEncoder {
    fun encode(payload: List<Int>): List<List<Int>> {
        require(payload.isNotEmpty() && payload.size <= 4095)
        require(payload.all { it in 0..255 })
        if (payload.size <= 7) return listOf(listOf(payload.size) + payload + List(7 - payload.size) { 0 })
        val first = listOf(0x10 or ((payload.size ushr 8) and 0x0F), payload.size and 0xFF) +
            payload.take(6)
        val rest = payload.drop(6).chunked(7)
        return listOf(first) + rest.mapIndexed { index, chunk ->
            listOf(0x20 or ((index + 1) and 0x0F)) + chunk + List(7 - chunk.size) { 0 }
        }
    }
}
