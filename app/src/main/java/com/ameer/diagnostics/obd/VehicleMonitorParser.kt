package com.ameer.diagnostics.obd

data class ReadinessStatus(
    val malfunctionIndicatorOn: Boolean,
    val storedDtcCount: Int,
    val monitorBytes: List<Int>
)

data class FreezeFrameValue(val pid: Int, val value: DecodedValue?)

/** Parsers for standardized Mode 01 monitor status and Mode 02 freeze-frame replies. */
object VehicleMonitorParser {
    fun parseReadiness(response: String): ReadinessStatus? {
        val bytes = ObdDecoders.parseHexBytes(response)
        val marker = bytes.indexOfFirst { it == 0x41 }
        if (marker < 0 || marker + 5 >= bytes.size || bytes[marker + 1] != 0x01) return null
        val a = bytes[marker + 2]
        return ReadinessStatus(
            malfunctionIndicatorOn = (a and 0x80) != 0,
            storedDtcCount = a and 0x7F,
            monitorBytes = bytes.subList(marker + 3, marker + 6).toList()
        )
    }

    /** Parses one Mode 02 PID response after any ISO-TP reassembly. */
    fun parseFreezeFramePid(response: String, requestedPid: Int): FreezeFrameValue? {
        require(requestedPid in 0..255)
        val bytes = ObdDecoders.parseHexBytes(response)
        val marker = bytes.indexOfFirst { it == 0x42 }
        // Mode 02 positive response: 42 PID frame-number A [B...]
        if (marker < 0 || marker + 3 >= bytes.size || bytes[marker + 1] != requestedPid) return null
        val a = bytes[marker + 3]
        val b = bytes.getOrNull(marker + 4) ?: 0
        val decoded = when (requestedPid) {
            0x05 -> ObdDecoders.decodeCoolant(a)
            0x0C -> ObdDecoders.decodeRpm(a, b)
            0x0D -> ObdDecoders.decodeSpeed(a)
            0x11 -> ObdDecoders.decodeThrottle(a)
            0x42 -> ObdDecoders.decodeControlModuleVoltage(a, b)
            else -> null
        }
        return FreezeFrameValue(requestedPid, decoded)
    }
}
