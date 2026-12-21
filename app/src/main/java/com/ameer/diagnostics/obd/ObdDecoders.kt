package com.ameer.diagnostics.obd

data class DecodedValue(val pid: String, val labelAr: String, val value: Double, val unit: String)

data class DecodedDtc(val code: String, val status: String)

object ObdDecoders {
    fun decodeRpm(a: Int, b: Int) = DecodedValue("010C", "سرعة دوران المحرك", (a * 256 + b) / 4.0, "RPM")
    fun decodeSpeed(a: Int) = DecodedValue("010D", "سرعة المركبة", a.toDouble(), "km/h")
    fun decodeCoolant(a: Int) = DecodedValue("0105", "حرارة سائل التبريد", (a - 40).toDouble(), "°C")
    fun decodeThrottle(a: Int) = DecodedValue("0111", "موضع الخانق", a * 100.0 / 255.0, "%")
    fun decodeControlModuleVoltage(a: Int, b: Int) =
        DecodedValue("0142", "جهد وحدة التحكم", (a * 256 + b) / 1000.0, "V")

    fun parseHexBytes(response: String): List<Int> =
        response.replace(">", " ")
            .replace("\r", " ")
            .replace("\n", " ")
            .split(Regex("\\s+"))
            .mapNotNull { token ->
                token.takeIf { it.matches(Regex("[0-9A-Fa-f]{2}")) }?.toInt(16)
            }

    fun decodeDtcPairs(bytes: List<Int>, status: String): List<DecodedDtc> {
        val result = mutableListOf<DecodedDtc>()
        for (index in bytes.indices step 2) {
            if (index + 1 >= bytes.size) break
            val a = bytes[index] and 0xFF
            val b = bytes[index + 1] and 0xFF
            if (a == 0 && b == 0) continue
            val family = when ((a ushr 6) and 0x03) {
                0 -> 'P'; 1 -> 'C'; 2 -> 'B'; else -> 'U'
            }
            val firstDigit = (a ushr 4) and 0x03
            val secondDigit = a and 0x0F
            val code = "%c%d%X%02X".format(family, firstDigit, secondDigit, b)
            result += DecodedDtc(code, status)
        }
        return result
    }
}
