package com.ameer.diagnostics.obd

data class ObdPidDefinition(
    val pid: Int,
    val nameAr: String,
    val unit: String,
    val dataBytes: Int
) {
    val request: String get() = "01%02X".format(pid)
}

/** Standardized generic OBD-II PIDs only; OEM-specific PIDs are intentionally excluded. */
object ObdPidCatalog {
    val supported = listOf(
        ObdPidDefinition(0x05, "حرارة سائل التبريد", "°C", 1),
        ObdPidDefinition(0x0B, "ضغط مجمع السحب", "kPa", 1),
        ObdPidDefinition(0x0C, "سرعة دوران المحرك", "RPM", 2),
        ObdPidDefinition(0x0D, "سرعة المركبة", "km/h", 1),
        ObdPidDefinition(0x0E, "تقديم توقيت الإشعال", "°", 1),
        ObdPidDefinition(0x0F, "حرارة هواء السحب", "°C", 1),
        ObdPidDefinition(0x10, "معدل تدفق الهواء", "g/s", 2),
        ObdPidDefinition(0x11, "موضع الخانق", "%", 1),
        ObdPidDefinition(0x42, "جهد وحدة التحكم", "V", 2)
    ).associateBy { it.pid }

    fun scanPlan(advertisedPids: Set<Int>): List<ObdPidDefinition> =
        advertisedPids.mapNotNull { supported[it] }.sortedBy { it.pid }
}
