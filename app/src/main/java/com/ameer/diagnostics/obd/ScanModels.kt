package com.ameer.diagnostics.obd

data class VehicleIdentity(
    val vin: String? = null,
    val make: String? = null,
    val model: String? = null,
    val modelYear: Int? = null,
    val engine: String? = null
)

data class ScanSession(
    val id: String,
    val startedAtEpochMs: Long,
    val vehicle: VehicleIdentity,
    val adapterName: String?,
    val protocolName: String?,
    val dtcs: List<DecodedDtc>,
    val liveValues: List<DecodedValue>,
    val warnings: List<String>,
    val readiness: ReadinessStatus? = null,
    val supportedPids: Set<Int> = emptySet()
)
