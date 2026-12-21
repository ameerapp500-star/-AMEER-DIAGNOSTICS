package com.ameer.diagnostics.obd

data class SupportedPidBlock(val basePid: Int, val supportedPids: Set<Int>, val hasNextBlock: Boolean)

object ObdResponseParser {
    fun parseSupportedPidBlock(response: String, requestedBasePid: Int): SupportedPidBlock? {
        require(requestedBasePid in listOf(0x00, 0x20, 0x40, 0x60, 0x80, 0xA0, 0xC0, 0xE0))
        val bytes = ObdDecoders.parseHexBytes(response)
        val marker = bytes.indexOfFirst { it == 0x41 }
        if (marker < 0 || marker + 5 >= bytes.size || bytes[marker + 1] != requestedBasePid) return null
        val mask = bytes.subList(marker + 2, marker + 6)
        val supported = linkedSetOf<Int>()
        for (bit in 0 until 32) {
            val byteIndex = bit / 8
            val bitIndex = 7 - (bit % 8)
            if ((mask[byteIndex] and (1 shl bitIndex)) != 0) supported += requestedBasePid + bit + 1
        }
        return SupportedPidBlock(requestedBasePid, supported, 0x20 in supported)
    }

    fun parseDtcResponse(response: String, expectedPositiveMode: Int, status: String): List<DecodedDtc> {
        val bytes = ObdDecoders.parseHexBytes(response)
        val positiveMode = (expectedPositiveMode + 0x40) and 0xFF
        val marker = bytes.indexOfFirst { it == positiveMode }
        if (marker < 0 || marker + 1 >= bytes.size) return emptyList()
        return ObdDecoders.decodeDtcPairs(bytes.drop(marker + 1), status)
    }

    /**
     * Decodes a VIN only after transport-level ISO-TP reassembly has produced one payload.
     * Expected positive response: 49 02 01 followed by 17 ASCII VIN characters.
     */
    fun parseVinReassembled(response: String): String? {
        val bytes = ObdDecoders.parseHexBytes(response)
        val marker = bytes.indexOfFirst { it == 0x49 }
        if (marker < 0 || marker + 2 >= bytes.size) return null
        if (bytes[marker + 1] != 0x02) return null
        val payload = bytes.drop(marker + 3)
        val vin = payload.take(17).map { it.toChar() }.joinToString("")
        return vin.takeIf { it.length == 17 && it.all { ch -> ch.isLetterOrDigit() } }
    }
}
