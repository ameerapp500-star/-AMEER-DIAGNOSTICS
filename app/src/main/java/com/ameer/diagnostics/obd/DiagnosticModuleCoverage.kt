package com.ameer.diagnostics.obd

enum class CoverageState { GENERIC_OBD_ONLY, PROFILE_REQUIRED, DRIVER_REQUIRED, OEM_DATA_REQUIRED, HARDWARE_VALIDATION_REQUIRED, VERIFIED }

data class ModuleCoverage(
    val module: DiagnosticModule,
    val state: CoverageState,
    val requiredCapabilities: Set<String>,
    val explanation: String
)

/**
 * Honest default coverage: the app never reports an enhanced ECU module as scanned
 * merely because the module appears in this catalog.
 */
object DiagnosticModuleCoverage {
    val baseline: List<ModuleCoverage> = listOf(
        ModuleCoverage(DiagnosticModule.ENGINE, CoverageState.GENERIC_OBD_ONLY, setOf("OBD-II"), "Standard emissions/powertrain services only; enhanced engine data requires a vehicle profile."),
        ModuleCoverage(DiagnosticModule.TRANSMISSION, CoverageState.PROFILE_REQUIRED, setOf("ECU addressing", "UDS/KWP profile", "OEM DTC definitions"), "Generic P0700 cannot replace a transmission ECU scan."),
        ModuleCoverage(DiagnosticModule.ABS, CoverageState.PROFILE_REQUIRED, setOf("ABS ECU address", "vehicle protocol", "OEM DTC definitions"), "Requires vehicle-specific ECU discovery and a compatible VCI."),
        ModuleCoverage(DiagnosticModule.SRS_AIRBAG, CoverageState.PROFILE_REQUIRED, setOf("SRS ECU address", "OEM DTC definitions", "safety-reviewed read path"), "Read-only coverage must be validated per vehicle; no deployment/actuation functions."),
        ModuleCoverage(DiagnosticModule.BODY, CoverageState.PROFILE_REQUIRED, setOf("BCM ECU address", "OEM protocol profile"), "Body functions vary by model and trim."),
        ModuleCoverage(DiagnosticModule.CHASSIS, CoverageState.PROFILE_REQUIRED, setOf("chassis ECU profile"), "Vehicle-specific definitions required."),
        ModuleCoverage(DiagnosticModule.HVAC, CoverageState.PROFILE_REQUIRED, setOf("HVAC ECU profile"), "Vehicle-specific definitions required."),
        ModuleCoverage(DiagnosticModule.TPMS, CoverageState.PROFILE_REQUIRED, setOf("TPMS ECU profile"), "Direct/indirect TPMS architecture varies."),
        ModuleCoverage(DiagnosticModule.INSTRUMENT_CLUSTER, CoverageState.PROFILE_REQUIRED, setOf("cluster ECU profile"), "Read-only identification/data only after validation."),
        ModuleCoverage(DiagnosticModule.GATEWAY, CoverageState.OEM_DATA_REQUIRED, setOf("gateway topology", "authorized access"), "Gateway routing and security are OEM-specific; no bypass."),
        ModuleCoverage(DiagnosticModule.HYBRID_EV, CoverageState.HARDWARE_VALIDATION_REQUIRED, setOf("HV-safe VCI", "OEM procedures", "trained operator"), "High-voltage systems require qualified procedures and hardware."),
        ModuleCoverage(DiagnosticModule.ADAS, CoverageState.HARDWARE_VALIDATION_REQUIRED, setOf("ADAS ECU profile", "OEM calibration data"), "Calibration and actuation are excluded from this read-only scope.")
    )

    fun forModule(module: DiagnosticModule): ModuleCoverage =
        baseline.first { it.module == module }
}
