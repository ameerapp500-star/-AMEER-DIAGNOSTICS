package com.ameer.diagnostics.obd

/**
 * Capability declarations are supplied by a real driver/adapter handshake.
 * A product name or marketing label must never be used to infer capabilities.
 */
enum class VciTransportKind { BLUETOOTH_CLASSIC, BLE, USB_HOST, WIFI, TCP_IP, VENDOR_SDK }
enum class VehicleProtocol {
    ISO_9141_2, ISO_14230_4_KWP, ISO_15765_4_CAN, SAE_J1850_PWM, SAE_J1850_VPW,
    CAN_FD, DOIP, J1939, VENDOR_DEFINED
}
enum class DiagnosticModule {
    ENGINE, TRANSMISSION, ABS, SRS_AIRBAG, BODY, CHASSIS, HVAC, TPMS,
    INSTRUMENT_CLUSTER, GATEWAY, HYBRID_EV, ADAS, UNKNOWN
}
enum class AdapterFamily {
    ELM327_COMPATIBLE, STN_BASED, J2534, DOIP_INTERFACE, CAN_FD_INTERFACE,
    OEM_VENDOR_SDK, UNKNOWN
}

data class VciDescriptor(
    val id: String,
    val displayName: String,
    val manufacturer: String? = null,
    val family: AdapterFamily,
    val transportKinds: Set<VciTransportKind>,
    val driverId: String,
    val requiresVendorSdk: Boolean = false
) {
    init {
        require(id.isNotBlank())
        require(displayName.isNotBlank())
        require(driverId.isNotBlank())
        require(transportKinds.isNotEmpty())
    }
}

data class VciCapabilities(
    val protocols: Set<VehicleProtocol>,
    val modules: Set<DiagnosticModule>,
    val readOnlyObdServices: Set<Int>,
    val supportsIsoTp: Boolean = false,
    val supportsCanFd: Boolean = false,
    val supportsDoip: Boolean = false,
    val vendorSpecific: Boolean = false
) {
    fun canReadService(service: Int): Boolean = service in readOnlyObdServices
    fun canScan(module: DiagnosticModule): Boolean = module in modules
}

data class VciConnectionInfo(
    val descriptor: VciDescriptor,
    val firmwareVersion: String?,
    val capabilities: VciCapabilities,
    val negotiatedProtocol: VehicleProtocol?
)

data class ModuleAvailability(
    val module: DiagnosticModule,
    val available: Boolean,
    val reason: String
)

object VciCompatibility {
    /** Conservative baseline for a standards-compliant generic OBD-II adapter. */
    val genericObdReadOnly = VciCapabilities(
        protocols = setOf(
            VehicleProtocol.ISO_9141_2,
            VehicleProtocol.ISO_14230_4_KWP,
            VehicleProtocol.ISO_15765_4_CAN,
            VehicleProtocol.SAE_J1850_PWM,
            VehicleProtocol.SAE_J1850_VPW
        ),
        modules = setOf(DiagnosticModule.ENGINE),
        readOnlyObdServices = setOf(0x01, 0x02, 0x03, 0x07, 0x09, 0x0A)
    )

    fun moduleAvailability(capabilities: VciCapabilities?): List<ModuleAvailability> =
        DiagnosticModule.entries.map { module ->
            when {
                capabilities == null -> ModuleAvailability(module, false, "No adapter handshake")
                module in capabilities.modules -> ModuleAvailability(module, true, "Declared by adapter capability handshake")
                module == DiagnosticModule.ENGINE && capabilities.readOnlyObdServices.isNotEmpty() ->
                    ModuleAvailability(module, true, "Generic OBD-II services declared")
                else -> ModuleAvailability(module, false, "Not declared by this adapter/vehicle profile")
            }
        }

    fun validateProtocol(
        requested: VehicleProtocol,
        capabilities: VciCapabilities
    ): Result<VehicleProtocol> =
        if (requested in capabilities.protocols) Result.success(requested)
        else Result.failure(IllegalArgumentException("Protocol is not declared by the connected adapter"))
}

/**
 * A driver is implemented only when the vendor publishes a usable Android API
 * or the transport protocol is independently documented and validated.
 */
interface VciDriverProvider {
    val driverId: String
    fun supports(descriptor: VciDescriptor): Boolean
    suspend fun connect(descriptor: VciDescriptor): VciConnectionInfo
    suspend fun disconnect()
    /** Sends adapter setup commands or whitelisted read-only OBD requests only. */
    suspend fun write(payload: ByteArray)
    suspend fun read(timeoutMs: Long): ByteArray
}

class VciDriverRegistry(providers: List<VciDriverProvider> = emptyList()) {
    private val drivers = providers.associateBy { it.driverId }

    fun availableDriverIds(): Set<String> = drivers.keys

    fun resolve(descriptor: VciDescriptor): VciDriverProvider? =
        drivers[descriptor.driverId]?.takeIf { it.supports(descriptor) }

    fun isSupportedByInstalledDriver(descriptor: VciDescriptor): Boolean =
        resolve(descriptor) != null
}
