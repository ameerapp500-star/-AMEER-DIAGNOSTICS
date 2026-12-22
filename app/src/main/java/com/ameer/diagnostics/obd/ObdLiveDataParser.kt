package com.ameer.diagnostics.obd

/** Decodes standardized Mode 01 positive responses (41 PID A [B...]). */
object ObdLiveDataParser {
    fun parsePidResponse(response: String, requestedPid: Int): DecodedValue? {
        require(requestedPid in 0..255)
        val bytes = ObdDecoders.parseHexBytes(response)
        val marker = bytes.indexOfFirst { it == 0x41 }
        if (marker < 0 || marker + 2 >= bytes.size || bytes[marker + 1] != requestedPid) return null
        val data = bytes.drop(marker + 2)
        val a = data[0]
        val b = data.getOrNull(1)
        return when (requestedPid) {
            0x05 -> ObdDecoders.decodeCoolant(a)
            0x0B -> DecodedValue("010B", "ضغط مجمع السحب", a.toDouble(), "kPa")
            0x0C -> b?.let { ObdDecoders.decodeRpm(a, it) }
            0x0D -> ObdDecoders.decodeSpeed(a)
            0x0E -> DecodedValue("010E", "تقديم توقيت الإشعال", a / 2.0 - 64.0, "°")
            0x0F -> DecodedValue("010F", "حرارة هواء السحب", (a - 40).toDouble(), "°C")
            0x10 -> b?.let { DecodedValue("0110", "معدل تدفق الهواء", (a * 256 + it) / 100.0, "g/s") }
            0x11 -> ObdDecoders.decodeThrottle(a)
            0x42 -> b?.let { ObdDecoders.decodeControlModuleVoltage(a, it) }
            else -> null
        }
    }

    fun parsePidResponses(responses: Map<Int, String>): List<DecodedValue> =
        responses.entries.sortedBy { it.key }.mapNotNull { (pid, response) -> parsePidResponse(response, pid) }
}
